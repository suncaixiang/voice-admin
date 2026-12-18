package com.voice.admin.config.service.impl;

import com.voice.admin.module.config.model.request.AdminSensitiveWordPageQuery;
import com.voice.admin.module.config.model.request.AdminSensitiveWordSaveDTO;
import com.voice.admin.module.config.model.response.AdminSensitiveWordVO;
import com.voice.admin.config.service.AdminSensitiveWordService;
import com.voice.admin.support.AdminAudit;
import com.voice.common.api.OffsetPage;
import com.voice.common.bean.ObjectUtils;
import com.voice.config.dataobject.SensitiveWordDO;
import com.voice.config.model.SensitiveWordQuery;
import com.voice.config.model.command.SensitiveWordCommand;
import com.voice.config.service.SensitiveWordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台屏蔽词。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
@Service
public class AdminSensitiveWordServiceImpl implements AdminSensitiveWordService {
    /** 屏蔽词规则。 */
    @Resource
    private SensitiveWordService words;

    @Override
    public OffsetPage<AdminSensitiveWordVO> page(AdminSensitiveWordPageQuery query) {
        // PageParam 统一提供复制能力，同时保留页码和业务筛选。
        SensitiveWordQuery condition = query.clone(SensitiveWordQuery.class);
        OffsetPage<SensitiveWordDO> result = words.page(condition);
        List<AdminSensitiveWordVO> items = ObjectUtils.convertList(result.items(), AdminSensitiveWordVO.class);
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    @Override
    public AdminSensitiveWordVO get(long id) {
        return words.get(id).clone(AdminSensitiveWordVO.class);
    }

    @Override
    public long create(AdminSensitiveWordSaveDTO request) {
        long id = words.create(request.clone(SensitiveWordCommand.class));
        AdminAudit.set(String.valueOf(id), null, text(request));
        return id;
    }

    @Override
    public void update(long id, AdminSensitiveWordSaveDTO request) {
        SensitiveWordDO before = words.get(id);
        words.update(id, request.clone(SensitiveWordCommand.class));
        AdminAudit.set(String.valueOf(id), text(before), text(request));
    }

    @Override
    public void delete(long id) {
        SensitiveWordDO before = words.get(id);
        words.delete(id);
        AdminAudit.set(String.valueOf(id), text(before), null);
    }

    private static String text(SensitiveWordDO row) {
        return row.getWordType() + " " + row.getWord();
    }

    private static String text(AdminSensitiveWordSaveDTO request) {
        return request.getWordType() + " " + request.getWord();
    }
}
