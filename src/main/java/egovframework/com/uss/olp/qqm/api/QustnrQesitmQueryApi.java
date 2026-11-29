package egovframework.com.uss.olp.qqm.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 설문문항 조회 API. 다른 설문 모듈은 COMTNQUSTNRQESITM 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface QustnrQesitmQueryApi {

    /**
     * 설문지의 문항 목록 (질문순번 오름차순)
     */
    List<QustnrQesitmSummary> listByQestnr(String qustnrTmplatId, String qestnrId);

    /**
     * 설문지의 문항 목록 (설문지ID, 문항ID 내림차순)
     *
     * @param searchCondition 1: 질문내용, 2: 등록자명
     */
    Page<QustnrQesitmSummary> search(String qustnrTmplatId, String qestnrId, String searchCondition,
                                     String searchKeyword, Pageable pageable);

    /**
     * @return 설문문항ID → 설문문항
     */
    Map<String, QustnrQesitmSummary> findByQesitmIds(Collection<String> qustnrQesitmIds);

}
