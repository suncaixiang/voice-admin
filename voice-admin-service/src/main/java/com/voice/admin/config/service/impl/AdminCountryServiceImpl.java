package com.voice.admin.config.service.impl;

import com.voice.admin.config.service.AdminCountryService;
import com.voice.admin.module.config.model.request.AdminCountryPageQuery;
import com.voice.admin.module.config.model.request.AdminCountrySaveDTO;
import com.voice.admin.module.config.model.response.AdminCountryVO;
import com.voice.admin.support.AdminAudit;
import com.voice.common.api.OffsetPage;
import com.voice.common.bean.ObjectUtils;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.config.dataobject.CountryDO;
import com.voice.config.model.CountryQuery;
import com.voice.config.model.command.CountryCommand;
import com.voice.config.service.CountryService;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.service.MediaResourceService;
import com.voice.user.util.AdminImages;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台国家配置。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
@Service
public class AdminCountryServiceImpl implements AdminCountryService {
    /** 国家规则。 */
    @Resource
    private CountryService countries;
    /** 旗帜必须是已经上传的运营后台对象。 */
    @Resource
    private MediaResourceService resources;
    /** 列表和详情用对象键拼公开地址，库里不存地址。 */
    @Resource
    private MediaStorageService storage;

    @Override
    public OffsetPage<AdminCountryVO> page(AdminCountryPageQuery query) {
        // PageParam 统一提供复制能力，同时保留页码和业务筛选。
        CountryQuery condition = query.clone(CountryQuery.class);
        OffsetPage<CountryDO> result = countries.page(condition);
        List<AdminCountryVO> items = ObjectUtils.convertList(result.items(), AdminCountryVO.class);
        // 库里只存对象键。列表要展示旗帜，公开地址在这里现拼，不回写。
        items.forEach(this::fillFlag);
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    @Override
    public AdminCountryVO get(long id) {
        AdminCountryVO item = countries.get(id).clone(AdminCountryVO.class);
        fillFlag(item);
        return item;
    }

    @Override
    public long create(AdminCountrySaveDTO request) {
        CountryCommand command = request.clone(CountryCommand.class);
        command.setFlagKey(flagKey(request.getFlagKey(), null));
        long id = countries.create(command);
        AdminAudit.set(String.valueOf(id), "", text(request));
        return id;
    }

    @Override
    public void update(long id, AdminCountrySaveDTO request) {
        CountryDO before = countries.get(id);
        CountryCommand command = request.clone(CountryCommand.class);
        command.setFlagKey(flagKey(request.getFlagKey(), before.getFlagKey()));
        countries.update(id, command);
        AdminAudit.set(String.valueOf(id), text(before), text(request));
    }

    private static String text(CountryDO row) {
        return row.getName() + " " + row.getAlpha2();
    }

    private static String text(AdminCountrySaveDTO request) {
        return request.getName() + " " + request.getAlpha2();
    }

    /**
     * 新增必须带已上传的旗帜。修改不传对象键时保留原来的键。
     */
    private String flagKey(String flagKey, String current) {
        if (flagKey == null || flagKey.isBlank()) {
            // 新增还没有旗帜。修改不传键时沿用当前键，避免把已有旗帜清掉。
            if (current == null || current.isBlank()) {
                throw new BizException(ErrorCode.BAD_REQUEST, "请上传旗帜");
            }
            return current;
        }
        // 只接受本后台已经上传的运营图，避免把用户私有对象或未登记的键当成旗帜。
        return AdminImages.requireUploaded(resources, flagKey.strip(), "旗帜不正确");
    }

    /**
     * 公开地址只放在响应里，方便页面直接展示。
     */
    private void fillFlag(AdminCountryVO item) {
        item.setFlagUrl(storage.publicUrl(item.getFlagKey()));
    }
}
