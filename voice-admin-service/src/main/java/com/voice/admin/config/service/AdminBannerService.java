package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminBannerPageQuery;
import com.voice.admin.module.config.model.request.AdminBannerSaveDTO;
import com.voice.admin.module.config.model.response.AdminBannerVO;
import com.voice.common.api.OffsetPage;

/**
 * 后台 Banner。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
public interface AdminBannerService {
    /**
     * 分页查询 Banner，包含未生效和停用的记录。
     *
     * @param query 筛选和分页
     * @return 当前页
     */
    OffsetPage<AdminBannerVO> page(AdminBannerPageQuery query);

    /**
     * Banner 详情。
     *
     * @param id 主键
     * @return Banner
     */
    AdminBannerVO get(long id);

    /**
     * 新增 Banner。
     *
     * @param request Banner 字段
     * @return 新主键
     */
    long create(AdminBannerSaveDTO request);

    /**
     * 修改 Banner。图片或跳转目标不传则保留原值。
     *
     * @param id      主键
     * @param request Banner 字段
     */
    void update(long id, AdminBannerSaveDTO request);
}
