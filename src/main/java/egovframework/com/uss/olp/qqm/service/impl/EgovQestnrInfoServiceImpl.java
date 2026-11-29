package egovframework.com.uss.olp.qqm.service.impl;

import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSort;
import egovframework.com.uss.olp.qqm.service.EgovQestnrInfoService;
import egovframework.com.uss.olp.qqm.service.QestnrInfoDTO;
import egovframework.com.uss.olp.qqm.service.QestnrInfoVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * 설문지 선택 팝업. 설문지는 설문관리 모듈의 조회 API 로 가져온다.
 */
@Service("qqmEgovQestnrInfoService")
@RequiredArgsConstructor
public class EgovQestnrInfoServiceImpl extends EgovAbstractServiceImpl implements EgovQestnrInfoService {

    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    @Override
    public Page<QestnrInfoDTO> list(QestnrInfoVO qestnrInfoVO) {
        return qestnrInfoQueryApi.search(qestnrInfoVO.getSearchCondition(), qestnrInfoVO.getSearchKeyword(),
                        PageRequest.of(qestnrInfoVO.getFirstIndex(), qestnrInfoVO.getRecordCountPerPage()),
                        QestnrInfoSort.LATEST_REGISTERED)
                .map(qe -> new QestnrInfoDTO(qe.qustnrTmplatId(), qe.qestnrId(), qe.qustnrSj(), qe.qustnrPurps(),
                        qe.qustnrWritingGuidanceCn(), qe.qustnrTrget(), qe.qustnrBgnde(), qe.qustnrEndde(),
                        qe.frstRegistPnttm(), qe.frstRegisterId(), qe.lastUpdtPnttm(), qe.lastUpdusrId(), qe.userNm(),
                        qe.qustnrTrgetNm()));
    }

}
