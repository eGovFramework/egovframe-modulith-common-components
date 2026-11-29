package egovframework.com.uat.uia.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 로그인 실패 횟수 보관 (MSATNUSERINFO 에 잠금 컬럼 없음, 잠금 시간 경과 시 자동 해제).
 * 애플리케이션 메모리에 보관하므로 재기동 시 초기화되며 인스턴스 간에 공유되지 않는다.
 */
@Component
public class LoginFailureCounter {

    private record Failure(int count, Instant expiresAt) {
    }

    private final ConcurrentHashMap<String, Failure> failures = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginFailureCounter() {
        this(Clock.systemUTC());
    }

    LoginFailureCounter(Clock clock) {
        this.clock = clock;
    }

    /** 실패 횟수가 기준 이상이고 잠금 시간이 지나지 않았으면 true */
    public boolean isLocked(String key, int lockCount) {
        Failure failure = current(key);
        return failure != null && failure.count() >= lockCount;
    }

    /** 실패를 기록하고(잠금 시간 갱신) 기준 횟수에 도달했으면 true */
    public boolean recordFailure(String key, int lockCount, Duration lockDuration) {
        Instant now = clock.instant();
        Failure updated = failures.compute(key, (k, old) -> {
            int count = old == null || !old.expiresAt().isAfter(now) ? 1 : old.count() + 1;
            return new Failure(count, now.plus(lockDuration));
        });
        purgeExpired(now);
        return updated.count() >= lockCount;
    }

    public void clear(String key) {
        failures.remove(key);
    }

    private Failure current(String key) {
        Failure failure = failures.get(key);
        if (failure != null && !failure.expiresAt().isAfter(clock.instant())) {
            failures.remove(key, failure);
            return null;
        }
        return failure;
    }

    // 존재하지 않는 아이디로의 시도가 쌓이지 않도록 만료된 항목을 정리한다.
    private void purgeExpired(Instant now) {
        if (failures.size() > 10_000) {
            failures.values().removeIf(failure -> !failure.expiresAt().isAfter(now));
        }
    }

}
