package egovframework.com.sec.rmt.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 롤 조회 API. 다른 모듈은 MSATNROLEINFO 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface RoleInfoQueryApi {

    /**
     * 롤 목록 (롤코드 오름차순)
     */
    Page<RoleSummary> page(Pageable pageable);

}
