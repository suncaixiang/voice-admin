package com.voice.admin.room.service;

import com.voice.admin.module.room.model.request.AdminRoomBackgroundPageQuery;
import com.voice.admin.module.room.model.request.AdminRoomBackgroundSaveDTO;
import com.voice.admin.module.room.model.request.AdminRoomDissolvePageQuery;
import com.voice.admin.module.room.model.request.AdminRoomDissolveReviewDTO;
import com.voice.admin.module.room.model.response.AdminRoomDissolveVO;
import com.voice.admin.module.room.model.request.AdminRoomCreateDTO;
import com.voice.admin.module.room.model.request.AdminRoomPageQuery;
import com.voice.admin.module.room.model.response.AdminRoomBackgroundVO;
import com.voice.admin.module.room.model.response.AdminRoomVO;
import com.voice.common.api.OffsetPage;

/**
 * 后台房间和背景图库。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
public interface AdminRoomService {
    /**
     * 房间分页。含已解散。
     *
     * @param query 筛选和分页
     * @return 当前页
     */
    OffsetPage<AdminRoomVO> page(AdminRoomPageQuery query);

    /**
     * 代建一间房。该用户已有未解散的房间时拒绝。
     *
     * @param request 房主、名称，封面/背景/简介可空
     * @return 新建的房间
     */
    AdminRoomVO create(AdminRoomCreateDTO request);

    /**
     * 解散一间仍有效的房间。
     *
     * @param roomNo 7 位房间号
     */
    void dissolve(String roomNo);

    /** 分页展示解散申请和处理结果。 */
    OffsetPage<AdminRoomDissolveVO> dissolveRequests(AdminRoomDissolvePageQuery query);

    /** 通过或拒绝待审申请。 */
    void reviewDissolve(AdminRoomDissolveReviewDTO request);

    /**
     * 背景图库分页。含停用。
     *
     * @param query 启用状态和分页
     * @return 当前页
     */
    OffsetPage<AdminRoomBackgroundVO> pageBackgrounds(AdminRoomBackgroundPageQuery query);

    /**
     * 新增一条背景。
     *
     * @param request 名称、对象键、启用和排序
     * @return 新主键
     */
    long createBackground(AdminRoomBackgroundSaveDTO request);

    /**
     * 修改一条背景。对象键不传则保留原图。
     *
     * @param id      主键
     * @param request 要写入的字段
     */
    void updateBackground(long id, AdminRoomBackgroundSaveDTO request);
}
