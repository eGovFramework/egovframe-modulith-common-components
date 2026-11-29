package egovframework.com.uss.olp.qmc.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 설문지 조회 API. 다른 설문 모듈은 COMTNQESTNRINFO 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface QestnrInfoQueryApi {

    /**
     * @param searchCondition 1: 설문제목, 2: 등록자명
     */
    Page<QestnrInfoSummary> search(String searchCondition, String searchKeyword, Pageable pageable, QestnrInfoSort sort);

    Optional<QestnrInfoSummary> find(String qustnrTmplatId, String qestnrId);

    /**
     * @return 설문지ID → 설문지
     */
    Map<String, QestnrInfoSummary> findByQestnrIds(Collection<String> qestnrIds);

    List<String> findQestnrIdsByTitleContaining(String keyword);

    /**
     * @return 설문지가 있고 date 가 설문기간(시작일~종료일, 양 끝 포함) 안이면 true
     */
    boolean isOpen(String qustnrTmplatId, String qestnrId, LocalDate date);

    /**
     * @return 설문지가 있고 date 가 설문 시작일 이후(시작일 포함)이면 true. 시작된 설문의 문항·항목은 수정·삭제할 수 없다.
     */
    boolean isStarted(String qustnrTmplatId, String qestnrId, LocalDate date);

}
