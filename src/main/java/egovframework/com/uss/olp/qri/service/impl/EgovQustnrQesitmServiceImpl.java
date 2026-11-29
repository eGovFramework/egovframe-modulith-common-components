package egovframework.com.uss.olp.qri.service.impl;

import egovframework.com.uss.olp.qim.api.QustnrIemQueryApi;
import egovframework.com.uss.olp.qim.api.QustnrIemSummary;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmQueryApi;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmSummary;
import egovframework.com.uss.olp.qri.service.*;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 설문문항 조회. 문항은 설문문항 모듈, 항목은 설문항목 모듈의 조회 API 로 가져온다.
 */
@Service("qriEgovQustnrQesitmService")
@RequiredArgsConstructor
public class EgovQustnrQesitmServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrQesitmService {

    private final QustnrQesitmQueryApi qustnrQesitmQueryApi;
    private final QustnrIemQueryApi qustnrIemQueryApi;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    /**
     * 응답 입력 화면용 문항·항목 목록. 문항(질문순번 순)마다 항목(항목순번 순)을 펼치고, 항목이 없는 문항은 한 행으로 둔다.
     */
    @Override
    public List<QustnrQesitmItemDTO> qustnrQesitmItemList(QustnrRspnsResultVO qustnrRspnsResultVO) {
        Map<String, List<QustnrIemSummary>> itemsByQesitm = qustnrIemQueryApi
                .listByQestnr(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId())
                .stream()
                .collect(Collectors.groupingBy(QustnrIemSummary::qustnrQesitmId, LinkedHashMap::new, Collectors.toList()));

        List<QustnrQesitmItemDTO> content = new ArrayList<>();
        for (QustnrQesitmSummary qqm : questions(qustnrRspnsResultVO)) {
            List<QustnrIemSummary> items = itemsByQesitm.getOrDefault(qqm.qustnrQesitmId(), List.of());
            if (items.isEmpty()) {
                content.add(new QustnrQesitmItemDTO(qqm.qustnrTmplatId(), qqm.qestnrId(), qqm.qustnrQesitmId(), null,
                        qqm.qestnSn(), qqm.qestnTyCode(), qqm.qestnCn(), qqm.mxmmChoiseCo(), null, null));
            }
            for (QustnrIemSummary qim : items) {
                content.add(new QustnrQesitmItemDTO(qqm.qustnrTmplatId(), qqm.qestnrId(), qqm.qustnrQesitmId(),
                        qim.qustnrIemId(), qqm.qestnSn(), qqm.qestnTyCode(), qqm.qestnCn(), qqm.mxmmChoiseCo(),
                        qim.iemSn(), qim.iemCn()));
            }
        }
        return content;
    }

    @Override
    public List<QustnrQesitmDTO> qustnrQesitmList(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return questions(qustnrRspnsResultVO).stream()
                .map(qqm -> new QustnrQesitmDTO(qqm.qustnrTmplatId(), qqm.qestnrId(), qqm.qustnrQesitmId(),
                        qqm.qestnTyCode(), qqm.qestnSn(), qqm.qestnCn(), qqm.mxmmChoiseCo(), qqm.frstRegistPnttm(),
                        qqm.frstRegisterId(), qqm.lastUpdtPnttm(), qqm.lastUpdusrId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<QustnrQesitmSummaryDTO> qustnrQesitmSummaryList(QustnrRspnsResultVO qustnrRspnsResultVO) {
        String qustnrSj = qestnrInfoQueryApi
                .find(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId())
                .map(QestnrInfoSummary::qustnrSj)
                .orElse("");
        return questions(qustnrRspnsResultVO).stream()
                .map(qqm -> new QustnrQesitmSummaryDTO(qqm.qustnrTmplatId(), qqm.qestnrId(), qqm.qustnrQesitmId(),
                        qustnrSj, qqm.qestnSn(), qqm.qestnTyCode(), qqm.qestnTyNm(), qqm.qestnCn(),
                        qqm.mxmmChoiseCo(), qqm.frstRegistPnttm(), qqm.frstRegisterId(), qqm.lastUpdtPnttm(),
                        qqm.lastUpdusrId(), qqm.userNm()))
                .collect(Collectors.toList());
    }

    private List<QustnrQesitmSummary> questions(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return qustnrQesitmQueryApi.listByQestnr(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId());
    }

}
