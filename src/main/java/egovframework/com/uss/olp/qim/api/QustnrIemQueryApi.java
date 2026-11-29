package egovframework.com.uss.olp.qim.api;

import java.util.List;

/**
 * 설문항목 조회 API. 다른 설문 모듈은 COMTNQUSTNRIEM 을 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface QustnrIemQueryApi {

    /**
     * 설문지의 항목 목록 (문항ID, 항목순번 오름차순)
     */
    List<QustnrIemSummary> listByQestnr(String qustnrTmplatId, String qestnrId);

}
