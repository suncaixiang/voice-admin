package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminSensitiveWordPageQuery;
import com.voice.admin.module.config.model.request.AdminSensitiveWordSaveDTO;
import com.voice.admin.module.config.model.response.AdminSensitiveWordVO;
import com.voice.common.api.OffsetPage;

/**
 * 后台屏蔽词。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
public interface AdminSensitiveWordService {
    /**
     * 分页查询屏蔽词。
     *
     * @param query 词、类型和页码
     * @return 当前页
     */
    OffsetPage<AdminSensitiveWordVO> page(AdminSensitiveWordPageQuery query);

    /**
     * 屏蔽词详情。
     *
     * @param id 主键
     * @return 屏蔽词
     */
    AdminSensitiveWordVO get(long id);

    /**
     * 新增屏蔽词。
     *
     * @param request 类型和词
     * @return 新主键
     */
    long create(AdminSensitiveWordSaveDTO request);

    /**
     * 修改屏蔽词。
     *
     * @param id 主键
     * @param request 类型和词
     */
    void update(long id, AdminSensitiveWordSaveDTO request);

    /**
     * 删除屏蔽词。
     *
     * @param id 主键
     */
    void delete(long id);
}
