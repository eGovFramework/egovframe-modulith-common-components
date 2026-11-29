package egovframework.com.uss.olp.qri.service;

import java.util.List;

public interface EgovQustnrIemService {

    List<QustnrIemDTO> qustnrIemList(QustnrRspnsResultVO qustnrRspnsResultVO);

    List<QustnrIemSummaryDTO> qustnrIemSummaryList(QustnrRspnsResultVO qustnrRspnsResultVO);

}
