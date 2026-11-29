package egovframework.com.ext.ops.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * BoardEvent 유실 보정. 이벤트가 사라져(재시작, 큐 초과, 리스너 예외) P 로 남았거나
 * 색인에 실패해 F 가 된 동기화 로그를 주기적으로 재처리한다.
 * <p>
 * 등록 후 retention 이 지난 로그는 자동 재처리 대상에서 제외한다(/ext/ops/reprocess 로 수동 처리).
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "opensearch.synclog.enabled", havingValue = "true")
public class EgovBbsSyncRetryScheduler {

    private final EgovOpenSearchManageService openSearchManageService;

    /**
     * 리스너가 아직 처리 중일 수 있는 P 로그를 건너뛰기 위한 유예 시간
     */
    @Value("${opensearch.synclog.retry.pending-grace:PT10M}")
    private Duration pendingGrace;

    /**
     * 자동 재처리 대상 보관 기간 (등록일시 기준)
     */
    @Value("${opensearch.synclog.retry.retention:P1D}")
    private Duration retention;

    @Scheduled(initialDelayString = "${opensearch.synclog.retry.initial-delay:PT1M}",
            fixedDelayString = "${opensearch.synclog.retry.interval:PT5M}")
    public void retry() {
        Instant now = Instant.now();
        Date oldest = Date.from(now.minus(retention));
        try {
            openSearchManageService.reprocessSyncLogsRegisteredBetween("P", oldest, Date.from(now.minus(pendingGrace)));
            openSearchManageService.reprocessSyncLogsRegisteredBetween("F", oldest, Date.from(now));
        } catch (RuntimeException e) {
            log.error("Board sync log retry failed", e);
        }
    }

}
