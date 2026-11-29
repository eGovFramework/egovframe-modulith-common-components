package egovframework.com.uss.olp.qtm.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 설문템플릿 조회 API. 다른 설문 모듈은 COMTNQUSTNRTMPLAT 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface QustnrTmplatQueryApi {

    List<QustnrTmplatSummary> findAll();

    /**
     * @return 설문템플릿ID → 설문템플릿유형
     */
    Map<String, String> findTypesByIds(Collection<String> qustnrTmplatIds);

    Optional<byte[]> findImage(String qustnrTmplatId);

}
