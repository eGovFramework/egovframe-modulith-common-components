package egovframework.com.sec.ram.api;

import java.util.List;

/**
 * 권한 조회 API. 다른 모듈은 MSATNAUTHORINFO 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface AuthorInfoQueryApi {

    List<AuthorSummary> findAll();

}
