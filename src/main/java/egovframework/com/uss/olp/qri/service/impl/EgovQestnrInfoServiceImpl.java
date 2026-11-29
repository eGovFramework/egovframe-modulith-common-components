package egovframework.com.uss.olp.qri.service.impl;

import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qri.service.EgovQestnrInfoService;
import egovframework.com.uss.olp.qri.service.QestnrInfoDTO;
import egovframework.com.uss.olp.qri.service.QestnrInfoSummaryDTO;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 설문지 조회. 설문지는 설문관리 모듈의 조회 API 로 가져온다.
 */
@Service("qriEgovQestnrInfoService")
@RequiredArgsConstructor
public class EgovQestnrInfoServiceImpl extends EgovAbstractServiceImpl implements EgovQestnrInfoService {

    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    @Override
    public QestnrInfoDTO detail(QustnrRspnsResultVO qustnrRspnsResultVO) {
        QestnrInfoSummary qe = find(qustnrRspnsResultVO);
        return new QestnrInfoDTO(qe.qustnrTmplatId(), qe.qestnrId(), qe.qustnrSj(), qe.qustnrPurps(),
                qe.qustnrWritingGuidanceCn(), qe.qustnrTrget(), qe.qustnrBgnde(), qe.qustnrEndde(),
                qe.frstRegistPnttm(), qe.frstRegisterId(), qe.lastUpdtPnttm(), qe.lastUpdusrId(), qe.userNm(),
                qe.qustnrTmplatTy(), qe.qustnrTrgetNm());
    }

    @Override
    public QestnrInfoSummaryDTO summary(QustnrRspnsResultVO qustnrRspnsResultVO) {
        QestnrInfoSummary qe = find(qustnrRspnsResultVO);
        return new QestnrInfoSummaryDTO(qe.qustnrTmplatId(), qe.qestnrId(), qe.qustnrSj(), qe.qustnrPurps(),
                qe.qustnrWritingGuidanceCn(), qe.qustnrTrget(), qe.qustnrBgnde(), qe.qustnrEndde(),
                qe.frstRegistPnttm(), qe.frstRegisterId(), qe.lastUpdtPnttm(), qe.lastUpdusrId(), qe.userNm(),
                qe.qustnrTrgetNm());
    }

    private QestnrInfoSummary find(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return qestnrInfoQueryApi.find(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId())
                .orElseThrow();
    }

}
