package egovframework.com.uss.olp.qri.service;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface EgovQustnrRspnsResultService {

    Page<QustnrRspnsResultDTO> list(QustnrRspnsResultVO qustnrRspnsResultVO);

    /**
     * 오늘이 설문기간(시작일~종료일) 안인지 여부. 기간 밖이면 응답을 등록할 수 없다.
     */
    boolean isOpen(QustnrRspnsResultVO qustnrRspnsResultVO);

    boolean insert(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo);

    List<QustnrRspnsResultMCStatsDTO> qustnrRspnsResultMCStats(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo);

    List<QustnrRspnsResultESStatsDTO> qustnrRspnsResultESStats(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo);

}
