package egovframework.com.sec.gmt.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 권한그룹 조회 API. 다른 모듈은 MSATNAUTHORGROUPINFO 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface AuthorGroupInfoQueryApi {

    /**
     * @param searchCondition 1: 그룹명
     */
    Page<AuthorGroupSummary> search(String searchCondition, String searchKeyword, Pageable pageable, AuthorGroupSort sort);

}
