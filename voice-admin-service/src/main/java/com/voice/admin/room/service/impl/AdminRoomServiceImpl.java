package com.voice.admin.room.service.impl;

import com.voice.admin.support.AdminContext;
import com.voice.room.service.RoomBackgroundService;
import com.voice.admin.module.room.model.request.AdminRoomBackgroundPageQuery;
import com.voice.admin.module.room.model.request.AdminRoomBackgroundSaveDTO;
import com.voice.admin.module.room.model.request.AdminRoomDissolvePageQuery;
import com.voice.admin.module.room.model.request.AdminRoomDissolveReviewDTO;
import com.voice.admin.module.room.model.response.AdminRoomDissolveVO;
import com.voice.admin.module.room.model.request.AdminRoomCreateDTO;
import com.voice.common.text.Texts;
import com.voice.room.enums.RoomDissolveReviewStatus;
import com.voice.room.model.RoomDissolveQuery;
import com.voice.room.model.RoomDissolveView;
import com.voice.room.model.command.RoomDissolveReviewCommand;
import com.voice.room.service.RoomDissolveService;
import com.voice.admin.module.room.model.request.AdminRoomPageQuery;
import com.voice.admin.module.room.model.response.AdminRoomBackgroundVO;
import com.voice.admin.module.room.model.response.AdminRoomVO;
import com.voice.admin.room.service.AdminRoomService;
import com.voice.admin.support.AdminAudit;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.room.model.RoomBackgroundView;
import com.voice.room.model.RoomAdminQuery;
import com.voice.room.model.RoomBackgroundQuery;
import com.voice.room.model.RoomView;
import com.voice.room.model.command.CreateRoomCommand;
import com.voice.room.model.command.RoomBackgroundCommand;
import com.voice.room.service.RoomService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 后台房间和背景图库。规则在 Core，这里拼出展示地址并记操作日志。
 *
 * @author scx
 */
@Service
public class AdminRoomServiceImpl implements AdminRoomService {
    /** 房间规则。 */
    @Resource
    private RoomService rooms;
    /** 房主解散申请及运营审核。 */
    @Resource
    private RoomDissolveService dissolutions;
    /** 运营图库读写独立于房间列表。 */
    @Resource
    private RoomBackgroundService backgrounds;
    /** 对象键拼公开地址。 */
    @Resource
    private MediaStorageService storage;

    /**
     * 含已解散。封面和背景按库存对象键拼地址，不按审核状态过滤。
     */
    @Override
    public OffsetPage<AdminRoomVO> page(AdminRoomPageQuery query) {
        // 未传筛选条件时沿用 Core 的默认分页。
        RoomAdminQuery condition = query == null ? new RoomAdminQuery() : query.clone(RoomAdminQuery.class);
        OffsetPage<RoomView> result = rooms.page(condition);
        List<AdminRoomVO> items = new ArrayList<>(result.items().size());
        for (RoomView view : result.items()) {
            items.add(room(view));
        }
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /**
     * 代建。封面可空。已有未解散的房间时 Core 返回 40903。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public AdminRoomVO create(AdminRoomCreateDTO request) {
        CreateRoomCommand command = request.clone(CreateRoomCommand.class);
        // 后台代建允许封面为空。房主已有未解散房间时由 Core 拒绝。
        RoomView created = rooms.createByAdmin(command, AdminContext.require().userId());
        AdminAudit.set(created.getRoomNo(), "", request.getOwnerUserId() + " " + request.getRoomName());
        return room(created);
    }

    /** 空筛选项不参与查询。 */
    @Override
    public OffsetPage<AdminRoomDissolveVO> dissolveRequests(AdminRoomDissolvePageQuery query) {
        var condition = query.clone(RoomDissolveQuery.class);
        condition.setRoomNo(Texts.blankToNull(query.getRoomNo()));
        String status = Texts.blankToNull(query.getReviewStatus());
        condition.setReviewStatus(status == null ? null : RoomDissolveReviewStatus.parse(status));
        var result = dissolutions.page(condition);
        var items = result.items().stream().map(AdminRoomServiceImpl::dissolveRequest).toList();
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /** 编号按字符串返回，避免前端数字精度丢失。 */
    private static AdminRoomDissolveVO dissolveRequest(RoomDissolveView row) {
        var item = row.clone(AdminRoomDissolveVO.class);
        item.setId(row.getId().toString());
        item.setReviewStatus(row.getReviewStatus().name());
        item.setReviewStatusName(row.getReviewStatus().getLabel());
        return item;
    }

    /** 操作人取自后台账号，审计摘要不复制内部备注。 */
    @Override
    public void reviewDissolve(AdminRoomDissolveReviewDTO request) {
        var status = RoomDissolveReviewStatus.parse(request.reviewStatus());
        dissolutions.review(new RoomDissolveReviewCommand(request.id(), status,
                AdminContext.require().userId(), Texts.blankToNull(request.reviewRemark())));
        AdminAudit.set(request.id().toString(), RoomDissolveReviewStatus.PENDING.name(), status.name());
    }

    /**
     * 解散仍有效的房间。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public void dissolve(String roomNo) {
        rooms.dissolveByRoomNo(roomNo, AdminContext.require().userId());
        AdminAudit.set(roomNo, "", "解散房间");
    }

    /**
     * 含停用。
     */
    @Override
    public OffsetPage<AdminRoomBackgroundVO> pageBackgrounds(AdminRoomBackgroundPageQuery query) {
        // 未传筛选条件时沿用 Core 的默认分页。
        RoomBackgroundQuery condition = query == null ? new RoomBackgroundQuery() : query.clone(RoomBackgroundQuery.class);
        OffsetPage<RoomBackgroundView> result = backgrounds.pageBackgrounds(condition);
        List<AdminRoomBackgroundVO> items = new ArrayList<>(result.items().size());
        for (RoomBackgroundView row : result.items()) {
            items.add(background(row));
        }
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /**
     * 新增背景。对象键由 Core 核运营图。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public long createBackground(AdminRoomBackgroundSaveDTO request) {
        RoomBackgroundCommand command = request.clone(RoomBackgroundCommand.class);
        long id = backgrounds.createBackground(command);
        AdminAudit.set(String.valueOf(id), "", request.getName());
        return id;
    }

    /**
     * 修改背景。不传对象键时保留原图。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public void updateBackground(long id, AdminRoomBackgroundSaveDTO request) {
        RoomBackgroundCommand command = request.clone(RoomBackgroundCommand.class);
        backgrounds.updateBackground(id, command);
        AdminAudit.set(String.valueOf(id), "", request.getName());
    }

    /**
     * 房间字段加上封面和背景地址。
     */
    private AdminRoomVO room(RoomView view) {
        AdminRoomVO item = view.clone(AdminRoomVO.class);
        item.setCoverUrl(storage.publicUrl(view.getCoverKey()));
        item.setBackgroundUrl(storage.publicUrl(view.getBackgroundKey()));
        return item;
    }

    /**
     * 图库字段加上公开地址。
     */
    private AdminRoomBackgroundVO background(RoomBackgroundView row) {
        AdminRoomBackgroundVO item = row.clone(AdminRoomBackgroundVO.class);
        item.setImageUrl(storage.publicUrl(row.getObjectKey()));
        return item;
    }
}
