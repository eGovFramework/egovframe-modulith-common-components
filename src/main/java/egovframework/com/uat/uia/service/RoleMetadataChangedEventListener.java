package egovframework.com.uat.uia.service;

import egovframework.com.sec.event.RoleMetadataChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.boot.security.bean.EgovReloadableFilterInvocationSecurityMetadataSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 롤-권한 매핑 변경 시 URL 인가 메타데이터를 DB 에서 다시 적재한다.
 * <p>
 * 이벤트는 유실될 수 있으므로(재시작, 재적재 실패) 재시도 후에도 실패하면 주기 재적재가 보정한다.
 * 주기 재적재는 다중 인스턴스 환경에서 다른 인스턴스의 변경을 반영하는 역할도 한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleMetadataChangedEventListener {

    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_MILLIS = 1000L;

    private final EgovReloadableFilterInvocationSecurityMetadataSource securityMetadataSource;

    @ApplicationModuleListener
    public void handle(RoleMetadataChangedEvent event) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                securityMetadataSource.reload();
                log.debug("Security metadata reloaded by role change at {}", event.occurredAt());
                return;
            } catch (Exception e) {
                if (attempt == MAX_ATTEMPTS) {
                    log.error("Security metadata reload failed after {} attempts (role change at {}). Periodic reload will retry.",
                            MAX_ATTEMPTS, event.occurredAt(), e);
                    return;
                }
                log.warn("Security metadata reload failed (attempt {}/{}), retrying", attempt, MAX_ATTEMPTS, e);
                if (!sleep(BACKOFF_MILLIS * attempt)) {
                    return;
                }
            }
        }
    }

    @Scheduled(initialDelayString = "${egov.security.metadata.reload.initial-delay:PT10M}",
            fixedDelayString = "${egov.security.metadata.reload.interval:PT10M}")
    public void reloadPeriodically() {
        try {
            securityMetadataSource.reload();
            log.debug("Security metadata reloaded periodically");
        } catch (Exception e) {
            log.error("Periodic security metadata reload failed", e);
        }
    }

    private boolean sleep(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

}
