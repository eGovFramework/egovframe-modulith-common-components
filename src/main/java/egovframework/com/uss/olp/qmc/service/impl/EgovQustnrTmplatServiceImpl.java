package egovframework.com.uss.olp.qmc.service.impl;

import egovframework.com.uss.olp.qmc.service.EgovQustnrTmplatService;
import egovframework.com.uss.olp.qmc.service.QustnrTmplatVO;
import egovframework.com.uss.olp.qtm.api.QustnrTmplatQueryApi;
import egovframework.com.uss.olp.qtm.api.QustnrTmplatSummary;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("qmcEgovQustnrTmplatService")
@RequiredArgsConstructor
public class EgovQustnrTmplatServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrTmplatService {

    private final QustnrTmplatQueryApi qustnrTmplatQueryApi;

    private static QustnrTmplatVO toVO(QustnrTmplatSummary summary) {
        QustnrTmplatVO qustnrTmplatVO = new QustnrTmplatVO();
        qustnrTmplatVO.setQustnrTmplatId(summary.qustnrTmplatId());
        qustnrTmplatVO.setQustnrTmplatTy(summary.qustnrTmplatTy());
        qustnrTmplatVO.setQustnrTmplatDc(summary.qustnrTmplatDc());
        qustnrTmplatVO.setQustnrTmplatPathNm(summary.qustnrTmplatPathNm());
        qustnrTmplatVO.setFrstRegisterId(summary.frstRegisterId());
        qustnrTmplatVO.setLastUpdusrId(summary.lastUpdusrId());
        qustnrTmplatVO.setQustnrTmplatImageByte(summary.qustnrTmplatImageInfo());
        return qustnrTmplatVO;
    }

    @Override
    public List<QustnrTmplatVO> list() {
        return qustnrTmplatQueryApi.findAll().stream().map(EgovQustnrTmplatServiceImpl::toVO).collect(Collectors.toList());
    }

    @Override
    public byte[] getImage(String qustnrTmplatId, Map<String, String> userInfo) {
        // 템플릿 이미지는 설문지 작성 시 공유 조회되므로 소유권 대신 로그인 여부만 확인한다.
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        return qustnrTmplatQueryApi.findImage(qustnrTmplatId)
                .orElseThrow(() -> new IllegalStateException("템플릿을 찾을 수 없습니다."));
    }

}
