package com.voice.admin.system.service.impl;

import com.voice.admin.auth.AdminSessions;
import com.voice.admin.module.system.model.request.AdminMenuSaveDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminRules;
import com.voice.admin.support.PermissionCacheInvalidator;
import com.voice.admin.support.ProtectedAdminPolicy;
import com.voice.admin.system.AdminMenuType;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.AdminViews;
import com.voice.admin.system.dao.SysLinkMapper;
import com.voice.admin.system.dao.SysMenuMapper;
import com.voice.admin.system.dataobject.SysMenuDO;
import com.voice.admin.system.service.AdminMenuService;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 菜单和操作权限。
 *
 * @author scx
 */
@Service
public class AdminMenuServiceImpl implements AdminMenuService {
    /** 后台权限写入与版本失效共用事务。 */
    @Resource
    private ProtectedAdminPolicy policy;
    /** 授权与权限版本在同一事务内提交。 */
    @Resource
    private PermissionCacheInvalidator invalidator;
    /** 菜单表。 */
    @Resource
    private SysMenuMapper menus;
    /** 账号角色、角色菜单关联。 */
    @Resource
    private SysLinkMapper links;
    /** 权限缓存。 */
    @Resource
    private AdminSessions sessions;

    @Override
    public List<AdminMenuVO> tree() {
        return AdminViews.tree(menus.listActive());
    }

    @Override
    public AdminMenuVO get(long id) {
        return AdminViews.menu(require(id), List.of());
    }

    @Override
    @Transactional
    public long create(AdminMenuSaveDTO request, AdminOperator operator) {
        // 与移动和删除共用策略行。锁后才查询父菜单，避免新增到已删除的节点。
        policy.lock();
        SysMenuDO menu = menu(request);
        // 新建还没有主键。传 0，成环检查不会把这条未入库的菜单当成自己的上级。
        prepare(menu, 0L);
        guardPermission(menu.getPermissionCode(), operator);
        menu.setCreatedBy(operator.getUserId());
        menu.setUpdatedBy(operator.getUserId());
        menu.setDeleted(0L);
        menus.insert(menu);
        AdminAudit.set(String.valueOf(menu.getId()), null, menu.getMenuName());
        return menu.getId();
    }

    @Override
    @Transactional
    public void update(long id, AdminMenuSaveDTO request, AdminOperator operator) {
        policy.lock();
        SysMenuDO previous = require(id);
        SysMenuDO menu = menu(request);
        // 仅使用已校验的路径主键和原始审计信息，客户端无权重置创建人或删除标记。
        menu.setId(id);
        menu.setCreatedBy(previous.getCreatedBy());
        menu.setDeleted(previous.getDeleted());
        prepare(menu, id);
        guardPermission(menu.getPermissionCode(), operator);
        AdminAudit.set(String.valueOf(id), previous.getMenuName(), menu.getMenuName());
        menu.setUpdatedBy(operator.getUserId());
        menus.updateById(menu);
        // 名称、排序和图标只影响菜单树，权限缓存仅保存启用的权限码。
        if (!java.util.Objects.equals(effectivePermission(previous), effectivePermission(menu))) {
            invalidator.invalidate(links.listUserIdsByMenu(menu.getId()));
        }
    }

    @Override
    @Transactional
    public void delete(long id, AdminOperator operator) {
        policy.lock();
        SysMenuDO menu = require(id);
        guardPermission(menu.getPermissionCode(), operator);
        // 先删子节点。父级直接软删后，子菜单会挂在一个已删除的上级上。
        if (menus.countChildren(id) > 0) {
            throw new BizException(ErrorCode.CONFLICT, "请先删除子菜单");
        }
        // 角色还拿着这个菜单时删除，授权关系会指向已删除的菜单。
        if (links.countRolesByMenu(id) > 0) {
            throw new BizException(ErrorCode.CONFLICT, "菜单已分配给角色");
        }
        AdminAudit.set(String.valueOf(id), menu.getMenuName(), null);
        menus.markDeleted(id, operator.getUserId());
    }

    @Override
    @Transactional
    public void changeStatus(long id, String status, AdminOperator operator) {
        policy.lock();
        SysMenuDO menu = require(id);
        guardPermission(menu.getPermissionCode(), operator);
        String next = AdminStatus.require(status).name();
        AdminAudit.set(String.valueOf(id), menu.getStatus(), next);
        if (next.equals(menu.getStatus())) {
            return;
        }
        menu.setStatus(next);
        menu.setUpdatedBy(operator.getUserId());
        menus.updateById(menu);
        // 纯目录没有权限码，启停不会改变权限集合。
        if (menu.getPermissionCode() != null && !menu.getPermissionCode().isBlank()) {
            invalidator.invalidate(links.listUserIdsByMenu(id));
        }
    }

    @Override
    public List<AdminMenuVO> visibleOf(long userId) {
        return AdminViews.tree(menus.listVisibleMenus(userId));
    }

    @Override
    public Set<String> permissionsOf(long userId, long version) {
        Set<String> cached = sessions.cachedPermissions(userId, version);
        // 空集合也是命中：这个账号确实没有权限。只有未缓存才查库。
        if (cached != null) {
            return cached;
        }
        Set<String> loaded = new HashSet<>(menus.listPermissionCodes(userId));
        sessions.storePermissions(userId, version, loaded);
        return loaded;
    }

    /** 主键及维护字段由服务端生成，防止后续请求字段扩展造成越权。 */
    private static SysMenuDO menu(AdminMenuSaveDTO request) {
        SysMenuDO menu = request.clone(SysMenuDO.class);
        menu.setId(null);
        return menu;
    }

    /** 与权限查询 SQL 保持一致，停用或未配置权限码的菜单不授予权限。 */
    private static String effectivePermission(SysMenuDO menu) {
        String code = menu.getPermissionCode();
        return AdminStatus.ENABLED.name().equals(menu.getStatus()) && code != null && !code.isBlank() ? code : null;
    }

    private void prepare(SysMenuDO menu, long id) {
        if (menu.getMenuName() == null || menu.getMenuName().isBlank() || menu.getMenuName().strip().length() > 64) {
            // 名称会进侧边栏。空的没法显示，超长会超出列宽。
            throw new BizException(ErrorCode.BAD_REQUEST, "菜单名称需要1到64个字符");
        }
        menu.setMenuName(menu.getMenuName().strip());
        AdminMenuType menuType = AdminMenuType.require(menu.getMenuType());
        menu.setMenuType(menuType.name());
        // 没选上级按根。根约定是 0，不查菜单表；选了上级则必须是还在的菜单。
        long parentId = menu.getParentId() == null ? 0L : menu.getParentId();
        if (parentId != 0L) {
            require(parentId);
        }
        // 改到自己的子孙下面会成环。新建还没有主键，不查。
        if (id != 0L && AdminRules.cycles(id, parentId, this::parentOf)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "菜单不能把自己设为上级");
        }
        menu.setParentId(parentId);
        String code = menu.getPermissionCode() == null ? "" : menu.getPermissionCode().strip();
        // 按钮只用于鉴权，没有标识就无法被接口注解引用。
        if (menuType == AdminMenuType.BUTTON && code.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "按钮需要权限标识");
        }
        // 标识要和接口注解的写法一致，避免菜单和接口对不上。
        if (!code.isEmpty() && !code.matches("[a-z0-9:-]{3,64}")) {
            throw new BizException(ErrorCode.BAD_REQUEST, "权限标识格式不正确");
        }
        // 修改时排除自己，否则原标识会和自己冲突。新建传 0，没有可排除的行。
        if (!code.isEmpty() && menus.countPermission(code, id) > 0) {
            throw new BizException(ErrorCode.CONFLICT, "权限标识已存在");
        }
        // 空标识写成 null。多个空串会撞上唯一索引，目录和页面可以没有权限码。
        menu.setPermissionCode(code.isEmpty() ? null : code);
        // 排序列不允许空。没填时写成 0，和表的默认一致。
        menu.setSort(menu.getSort() == null ? 0 : menu.getSort());
        // 只有显式传 0 才隐藏。空值按可见，避免新建菜单从侧边栏消失。
        menu.setVisible(menu.getVisible() != null && menu.getVisible() == 0 ? 0 : 1);
        // 没选状态按启用。后面再按枚举校验，非法值不会写成自由文本。
        if (menu.getStatus() == null || menu.getStatus().isBlank()) {
            menu.setStatus(AdminStatus.ENABLED.name());
        }
        menu.setStatus(AdminStatus.require(menu.getStatus()).name());
        // 空白备注不当成一串空格存进去。
        menu.setRemark(menu.getRemark() == null || menu.getRemark().isBlank() ? null : menu.getRemark().strip());
    }

    private void guardPermission(String code, AdminOperator operator) {
        // 目录和页面可以没有权限标识，没有可越权的码。
        if (code == null || code.isBlank()) {
            return;
        }
        // 不能给菜单挂上自己没有的权限，否则等于给自己扩权。
        AdminRules.subset(operator.getPermissions(), List.of(code), operator.isProtectedAdmin());
    }

    private long parentOf(long id) {
        SysMenuDO menu = menus.selectById(id);
        // 上级已删除或缺失时走到根，成环检查会停，而不是沿着坏数据一直找。
        if (menu == null || menu.getDeleted() == null || menu.getDeleted() != 0L || menu.getParentId() == null) {
            return 0L;
        }
        return menu.getParentId();
    }

    private SysMenuDO require(long id) {
        SysMenuDO menu = menus.selectById(id);
        // 软删仍占主键。已删除的菜单不能再改、再授权。
        if (menu == null || menu.getDeleted() == null || menu.getDeleted() != 0L) {
            throw new BizException(ErrorCode.NOT_FOUND, "菜单不存在");
        }
        return menu;
    }
}
