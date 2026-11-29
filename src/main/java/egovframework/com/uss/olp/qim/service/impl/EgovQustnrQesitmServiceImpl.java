package egovframework.com.uss.olp.qim.service.impl;

import egovframework.com.uss.olp.qim.service.EgovQustnrQesitmService;
import egovframework.com.uss.olp.qim.service.QustnrQesitmDTO;
import egovframework.com.uss.olp.qim.service.QustnrQesitmVO;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmQueryApi;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * 설문문항 선택 팝업. 문항은 설문문항 모듈의 조회 API 로 가져온다.
 */
@Service("qimEgovQustnrQesitmService")
@RequiredArgsConstructor
public class EgovQustnrQesitmServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrQesitmService {

    private final QustnrQesitmQueryApi qustnrQesitmQueryApi;

    @Override
    public Page<QustnrQesitmDTO> list(QustnrQesitmVO qustnrQesitmVO) {
        return qustnrQesitmQueryApi.search(qustnrQesitmVO.getQustnrTmplatId(), qustnrQesitmVO.getQestnrId(),
                        qustnrQesitmVO.getSearchCondition(), qustnrQesitmVO.getSearchKeyword(),
                        PageRequest.of(qustnrQesitmVO.getFirstIndex(), qustnrQesitmVO.getRecordCountPerPage()))
                .map(qqm -> new QustnrQesitmDTO(qqm.qestnrId(), qqm.qustnrQesitmId(), qqm.qustnrTmplatId(),
                        qqm.qestnSn(), qqm.qestnTyCode(), qqm.qestnCn(), qqm.mxmmChoiseCo(), qqm.frstRegistPnttm(),
                        qqm.frstRegisterId(), qqm.lastUpdtPnttm(), qqm.lastUpdusrId(), qqm.userNm()));
    }

}
