package egovframework.com.sym.ccm.ccc.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 공통분류코드 조회 API. 다른 모듈은 COMTCCMMNCLCODE 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface CmmnClCodeQueryApi {

    /**
     * 사용중(USE_AT = 'Y')인 공통분류코드 목록
     */
    List<CmmnClCodeSummary> findAllInUse();

    /**
     * @return 분류코드 → 분류코드명
     */
    Map<String, String> findNames(Collection<String> clCodes);

}
