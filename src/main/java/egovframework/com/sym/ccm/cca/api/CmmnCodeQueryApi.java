package egovframework.com.sym.ccm.cca.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 공통코드 조회 API. 다른 모듈은 COMTCCMMNCODE 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface CmmnCodeQueryApi {

    List<CmmnCodeSummary> findAllByClCode(String clCode);

    /**
     * 사용중(USE_AT = 'Y')인 공통코드ID 목록
     */
    List<String> findCodeIdsInUse();

    /**
     * @return 코드ID → 코드ID명
     */
    Map<String, String> findNames(Collection<String> codeIds);

}
