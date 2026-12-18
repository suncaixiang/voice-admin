package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminCountryPageQuery;
import com.voice.admin.module.config.model.request.AdminCountrySaveDTO;
import com.voice.admin.module.config.model.response.AdminCountryVO;
import com.voice.common.api.OffsetPage;

/**
 * 后台国家配置。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
public interface AdminCountryService {
    /**
     * 分页查询国家，包含停用的记录。
     *
     * @param query 筛选和分页
     * @return 当前页
     */
    OffsetPage<AdminCountryVO> page(AdminCountryPageQuery query);

    /**
     * 国家详情。
     *
     * @param id 主键
     * @return 国家
     */
    AdminCountryVO get(long id);

    /**
     * 新增国家。旗帜只保存公开地址。
     *
     * @param request 国家字段
     * @return 新主键
     */
    long create(AdminCountrySaveDTO request);

    /**
     * 修改国家。
     *
     * @param id      主键
     * @param request 国家字段
     */
    void update(long id, AdminCountrySaveDTO request);
}
