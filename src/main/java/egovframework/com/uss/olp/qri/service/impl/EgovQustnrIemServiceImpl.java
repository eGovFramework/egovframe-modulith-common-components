package egovframework.com.uss.olp.qri.service.impl;

import egovframework.com.uss.olp.qim.api.QustnrIemQueryApi;
import egovframework.com.uss.olp.qim.api.QustnrIemSummary;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmQueryApi;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmSummary;
import egovframework.com.uss.olp.qri.service.EgovQustnrIemService;
import egovframework.com.uss.olp.qri.service.QustnrIemDTO;
import egovframework.com.uss.olp.qri.service.QustnrIemSummaryDTO;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 설문항목 조회. 항목은 설문항목 모듈의 조회 API 로 가져온다.
 */
@Service("qriEgovQustnrIemService")
@RequiredArgsConstructor
public class EgovQustnrIemServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrIemService {

    private final QustnrIemQueryApi qustnrIemQueryApi;
    private final QustnrQesitmQueryApi qustnrQesitmQueryApi;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    @Override
    public List<QustnrIemDTO> qustnrIemList(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return items(qustnrRspnsResultVO).stream()
                .map(qim -> new QustnrIemDTO(qim.qustnrTmplatId(), qim.qestnrId(), qim.qustnrQesitmId(),
                        qim.qustnrIemId(), qim.iemSn(), qim.iemCn(), qim.etcAnswerAt(), qim.frstRegistPnttm(),
                        qim.frstRegisterId(), qim.lastUpdtPnttm(), qim.lastUpdusrId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<QustnrIemSummaryDTO> qustnrIemSummaryList(QustnrRspnsResultVO qustnrRspnsResultVO) {
        List<QustnrIemSummary> items = items(qustnrRspnsResultVO);
        Map<String, QestnrInfoSummary> qestnrInfos = qestnrInfoQueryApi.findByQestnrIds(
                items.stream().map(QustnrIemSummary::qestnrId).collect(Collectors.toSet()));
        Map<String, QustnrQesitmSummary> qustnrQesitms = qustnrQesitmQueryApi.findByQesitmIds(
                items.stream().map(QustnrIemSummary::qustnrQesitmId).collect(Collectors.toSet()));
        return items.stream().map(qim -> {
            QestnrInfoSummary qe = qestnrInfos.get(qim.qestnrId());
            QustnrQesitmSummary qqm = qustnrQesitms.get(qim.qustnrQesitmId());
            String qustnrSj = qe != null && qe.qustnrSj() != null ? qe.qustnrSj() : "";
            String qestnCn = qqm != null && qqm.qestnCn() != null ? qqm.qestnCn() : "";
            return new QustnrIemSummaryDTO(qim.qustnrTmplatId(), qim.qestnrId(), qustnrSj, qim.qustnrQesitmId(),
                    qestnCn, qim.qustnrIemId(), qim.iemSn(), qim.iemCn(), qim.etcAnswerAt(), qim.frstRegistPnttm(),
                    qim.frstRegisterId(), qim.lastUpdtPnttm(), qim.lastUpdusrId(), qim.userNm());
        }).collect(Collectors.toList());
    }

    private List<QustnrIemSummary> items(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return qustnrIemQueryApi.listByQestnr(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId());
    }

}
