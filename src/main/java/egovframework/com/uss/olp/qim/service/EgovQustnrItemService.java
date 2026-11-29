package egovframework.com.uss.olp.qim.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovQustnrItemService {

    Page<QustnrIemDTO> list(QustnrIemVO qustnrIemVO);

    /**
     * 설문문항의 항목 목록 (설문문항 화면의 항목 팝업)
     */
    Page<QustnrIemDTO> listByQesitm(QustnrIemVO qustnrIemVO);

    QustnrIemDTO detail(QustnrIemVO qustnrIemVO, Map<String, String> userInfo);

    /**
     * 설문이 시작(시작일 이후)되었는지 여부. 시작된 설문에는 문항·항목을 등록할 수 없다.
     */
    boolean isQestnrStarted(String qustnrTmplatId, String qestnrId);

    QustnrIemVO insert(QustnrIemVO qustnrIemVO, Map<String, String> userInfo);

    QustnrIemVO update(QustnrIemVO qustnrIemVO, Map<String, String> userInfo);

    boolean delete(QustnrIemVO qustnrIemVO, Map<String, String> userInfo);

}
