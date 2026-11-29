package egovframework.com.uss.olp.qmc.service.impl;

import egovframework.com.uss.olp.qmc.api.QestnrInfoSort;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qmc.entity.QestnrInfo;
import egovframework.com.uss.olp.qmc.entity.QestnrInfoId;
import egovframework.com.uss.olp.qmc.event.QestnrInfoDeletingEvent;
import egovframework.com.uss.olp.qmc.repository.EgovQestnrInfoRepository;
import egovframework.com.uss.olp.qmc.service.EgovQestnrInfoService;
import egovframework.com.uss.olp.qmc.service.QestnrInfoDTO;
import egovframework.com.uss.olp.qmc.service.QestnrInfoVO;
import egovframework.com.uss.olp.qmc.util.EgovQestnrInfoUtility;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Service("qmcEgovQestnrInfoService")
public class EgovQestnrInfoServiceImpl extends EgovAbstractServiceImpl implements EgovQestnrInfoService {

    private final EgovQestnrInfoRepository repository;
    private final EgovIdGnrService idgenService;
    private final QestnrInfoQueryApiImpl qestnrInfoQueryApi;
    private final ApplicationEventPublisher eventPublisher;

    public EgovQestnrInfoServiceImpl(
            EgovQestnrInfoRepository repository,
            @Qualifier("egovQustnrManageIdGnrService") EgovIdGnrService idgenService,
            QestnrInfoQueryApiImpl qestnrInfoQueryApi,
            ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.qestnrInfoQueryApi = qestnrInfoQueryApi;
        this.eventPublisher = eventPublisher;
    }

    private static QestnrInfoDTO toDTO(QestnrInfoSummary summary) {
        return new QestnrInfoDTO(summary.qustnrTmplatId(), summary.qestnrId(), summary.qustnrSj(),
                summary.qustnrPurps(), summary.qustnrWritingGuidanceCn(), summary.qustnrTrget(),
                summary.qustnrBgnde(), summary.qustnrEndde(), summary.frstRegistPnttm(), summary.frstRegisterId(),
                summary.lastUpdtPnttm(), summary.lastUpdusrId(), summary.userNm(), summary.qustnrTmplatTy(),
                summary.qustnrTrgetNm());
    }

    @Override
    public Page<QestnrInfoDTO> list(QestnrInfoVO qestnrInfoVO) {
        Pageable pageable = PageRequest.of(qestnrInfoVO.getFirstIndex(), qestnrInfoVO.getRecordCountPerPage());
        return qestnrInfoQueryApi.search(qestnrInfoVO.getSearchCondition(), qestnrInfoVO.getSearchKeyword(),
                pageable, QestnrInfoSort.QESTNR_ID_DESC).map(EgovQestnrInfoServiceImpl::toDTO);
    }

    @Override
    public QestnrInfoDTO detail(QestnrInfoVO qestnrInfoVO) {
        return qestnrInfoQueryApi.findByQestnrId(qestnrInfoVO.getQestnrId())
                .map(EgovQestnrInfoServiceImpl::toDTO)
                .orElseThrow();
    }

    @Transactional
    @Override
    public QestnrInfoVO insert(QestnrInfoVO qestnrInfoVO, Map<String, String> userInfo) {
        try {
            String qestnrId = idgenService.getNextStringId();
            qestnrInfoVO.setQestnrId(qestnrId);

            QestnrInfo qestnrInfo = EgovQestnrInfoUtility.qestnrInfoVOToEntiry(qestnrInfoVO);
            qestnrInfo.setQustnrBgnde(qestnrInfo.getQustnrBgnde().replace("-", ""));
            qestnrInfo.setQustnrEndde(qestnrInfo.getQustnrEndde().replace("-", ""));
            qestnrInfo.setFrstRegistPnttm(LocalDateTime.now());
            qestnrInfo.setFrstRegisterId(userInfo.get("uniqId"));
            qestnrInfo.setLastUpdtPnttm(LocalDateTime.now());
            qestnrInfo.setLastUpdusrId(userInfo.get("uniqId"));
            return EgovQestnrInfoUtility.quesnrInfoEntityToVO(repository.save(qestnrInfo));
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public QestnrInfoVO update(QestnrInfoVO qestnrInfoVO, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        QestnrInfoId qestnrInfoId = new QestnrInfoId();
        qestnrInfoId.setQustnrTmplatId(qestnrInfoVO.getQustnrTmplatId());
        qestnrInfoId.setQestnrId(qestnrInfoVO.getQestnrId());

        return repository.findById(qestnrInfoId)
                .map(item -> {
                    if (!Objects.equals(uniqId, item.getFrstRegisterId())) {
                        throw new IllegalStateException("권한이 없습니다.");
                    }
                    return updateItem(item, qestnrInfoVO, uniqId);
                })
                .map(repository::save)
                .map(EgovQestnrInfoUtility::quesnrInfoEntityToVO)
                .orElse(null);
    }

    @Transactional
    @Override
    public boolean delete(QestnrInfoVO qestnrInfoVO, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        String qustnrTmplatId = qestnrInfoVO.getQustnrTmplatId();
        String qestnrId = qestnrInfoVO.getQestnrId();

        QestnrInfoId qestnrInfoId = new QestnrInfoId();
        qestnrInfoId.setQustnrTmplatId(qustnrTmplatId);
        qestnrInfoId.setQestnrId(qestnrId);

        return repository.findById(qestnrInfoId)
                .map(result -> {
                    if (!Objects.equals(uniqId, result.getFrstRegisterId())) {
                        throw new IllegalStateException("권한이 없습니다.");
                    }
                    // 하위 데이터(문항·응답자 > 항목·응답결과)는 각 소유 모듈이 동기 리스너로 먼저 삭제
                    eventPublisher.publishEvent(new QestnrInfoDeletingEvent(qustnrTmplatId, qestnrId));
                    repository.delete(result);
                    return true;
                })
                .orElse(false);
    }

    private QestnrInfo updateItem(QestnrInfo qestnrInfo, QestnrInfoVO qestnrInfoVO, String uniqId) {
        qestnrInfo.setQustnrSj(qestnrInfoVO.getQustnrSj());
        qestnrInfo.setQustnrPurps(qestnrInfoVO.getQustnrPurps());
        qestnrInfo.setQustnrWritingGuidanceCn(qestnrInfoVO.getQustnrWritingGuidanceCn());
        qestnrInfo.setQustnrTrget(qestnrInfoVO.getQustnrTrget());
        qestnrInfo.setQustnrBgnde(qestnrInfoVO.getQustnrBgnde().replace("-", ""));
        qestnrInfo.setQustnrEndde(qestnrInfoVO.getQustnrEndde().replace("-", ""));
        qestnrInfo.setLastUpdtPnttm(LocalDateTime.now());
        qestnrInfo.setLastUpdusrId(uniqId);
        return qestnrInfo;
    }

}
