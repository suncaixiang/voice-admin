package com.voice.admin.config.service.impl;

import com.voice.admin.module.config.model.request.AdminMediaReviewDecision;
import com.voice.admin.support.AdminContext;
import com.voice.user.service.MediaReviewService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * 人工审核按整批重试，数据库锁超时不得误判为已回滚的死锁。
 *
 * @author scx
 */
class AdminMediaReviewRetryTest {
    /** 每次调用都经过 Core 的业务库事务代理。 */
    private final MediaReviewService core = mock(MediaReviewService.class);
    /** 后台入口。 */
    private final AdminMediaReviewServiceImpl service = new AdminMediaReviewServiceImpl();
    /** 同一审批人的批量决策。 */
    private final AdminMediaReviewDecision request = new AdminMediaReviewDecision();

    /** 模拟审核身份和请求。 */
    @BeforeEach
    void prepare() {
        AdminContext.set(new AdminContext.Session(7L, "reviewer", "", false, false, Set.of()));
        ReflectionTestUtils.setField(service, "reviews", core);
        request.setIds(List.of(9L, 3L));
        request.setPassed(true);
    }

    /** 防止审核人泄漏到其他用例。 */
    @AfterEach
    void clear() {
        AdminContext.clear();
    }

    /** 审核列表同时保留原图、机审结论、人工进度和当前展示结论。 */
    @Test
    void pendingListIncludesAllReviewStates() {
        var storage = mock(com.voice.infrastructure.media.MediaStorageService.class);
        ReflectionTestUtils.setField(service, "storage", storage);
        var item = new com.voice.user.model.MediaReviewItem();
        item.setMachineStatus("REJECT");
        item.setHumanStatus("PENDING");
        item.setEffectiveStatus("REJECTED");
        item.setObjectKey("original");
        when(storage.publicUrl("original")).thenReturn("original-url");
        var query = new com.voice.common.api.PageParam();
        query.setPage(1);
        query.setSize(20);
        when(core.pending(1, 20)).thenReturn(new com.voice.common.api.OffsetPage<>(List.of(item), 1, 1, 20));
        var result = service.page(query).items().getFirst();
        assertEquals("original-url", result.getUrl());
        assertEquals("REJECT", result.getMachineStatus());
        assertEquals("PENDING", result.getHumanStatus());
        assertEquals("REJECTED", result.getEffectiveStatus());
    }

    /** 首次被选为死锁回滚事务后，原审核人重试全部记录一次。 */
    @Test
    void retriesWholeBatchAfterDeadlock() {
        doThrow(new CannotAcquireLockException("deadlock", new SQLException("deadlock", "40001", 1213)))
                .doNothing().when(core).decide(request.getIds(), true, 7L, null);
        service.decide(request);
        verify(core, times(2)).decide(request.getIds(), true, 7L, null);
    }

    /** 锁等待超时不在后台入口盲目重放。 */
    @Test
    void doesNotRetryLockTimeout() {
        doThrow(new CannotAcquireLockException("timeout", new SQLException("timeout", "HY000", 1205)))
                .when(core).decide(request.getIds(), true, 7L, null);
        assertThrows(CannotAcquireLockException.class, () -> service.decide(request));
        verify(core).decide(request.getIds(), true, 7L, null);
    }
}
