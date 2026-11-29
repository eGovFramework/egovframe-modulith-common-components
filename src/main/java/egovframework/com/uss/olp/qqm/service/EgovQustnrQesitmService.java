package egovframework.com.uss.olp.qqm.service;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface EgovQustnrQesitmService {

    Page<QustnrQesitmDTO> list(QustnrQesitmVO qustnrQesitmVO);

    /**
     * 설문지의 문항 목록 (설문관리 화면의 문항 목록)
     */
    Page<QustnrQesitmDTO> listByQestnr(QustnrQesitmVO qustnrQesitmVO);

    QustnrQesitmDTO detail(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo);

    /**
     * 설문이 시작(시작일 이후)되었는지 여부. 시작된 설문에는 문항·항목을 등록할 수 없다.
     */
    boolean isQestnrStarted(String qustnrTmplatId, String qestnrId);

    QustnrQesitmVO insert(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo);

    QustnrQesitmVO update(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo);

    boolean delete(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo);

    List<QustnrQesitmDTO> qustnrQusitmList(QustnrQesitmVO qustnrQesitmVO);

}
