package egovframework.com.sec.event;

import java.time.LocalDateTime;

/**
 * author 모듈에서 역할(Role)-권한 매핑이 변경되었음을 알리는 도메인 이벤트.
 * login 모듈은 이 이벤트를 구독해 인가 메타데이터 캐시를 갱신한다.
 */
public record RoleMetadataChangedEvent(LocalDateTime occurredAt) {

    public static RoleMetadataChangedEvent now() {
        return new RoleMetadataChangedEvent(LocalDateTime.now());
    }
}
