package egovframework.com.uss.olp.qqm.service.impl;

import com.querydsl.core.BooleanBuilder;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmSummary;
import egovframework.com.uss.olp.qqm.entity.QQustnrQesitm;
import egovframework.com.uss.olp.qqm.entity.QustnrQesitm;
import egovframework.com.uss.olp.qqm.entity.QustnrQesitmId;
import egovframework.com.uss.olp.qqm.event.QustnrQesitmDeletingEvent;
import egovframework.com.uss.olp.qqm.repository.EgovQustnrQesitmRepository;
import egovframework.com.uss.olp.qqm.service.EgovQustnrQesitmService;
import egovframework.com.uss.olp.qqm.service.QustnrQesitmDTO;
import egovframework.com.uss.olp.qqm.service.QustnrQesitmVO;
import egovframework.com.uss.olp.qqm.util.EgovQustnrQesitmUtility;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("qqmEgovQustnrQesitmService")
public class EgovQustnrQesitmServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrQesitmService {

    private final EgovQustnrQesitmRepository repository;
    private final EgovIdGnrService idgenService;
    private final QustnrQesitmQueryApiImpl qustnrQesitmQueryApi;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;
    private final ApplicationEventPublisher eventPublisher;

    public EgovQustnrQesitmServiceImpl(
            EgovQustnrQesitmRepository repository,
            @Qualifier("egovQustnrQestnManageIdGnrService") EgovIdGnrService idgenService,
            QustnrQesitmQueryApiImpl qustnrQesitmQueryApi,
            QestnrInfoQueryApi qestnrInfoQueryApi,
            ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.qustnrQesitmQueryApi = qustnrQesitmQueryApi;
        this.qestnrInfoQueryApi = qestnrInfoQueryApi;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 상세 조회는 로그인 사용자 누구나 가능하다. 수정·삭제는 등록자만 가능(@OwnerCheck, assertOwner).
     */
    private static void assertAuthenticated(Map<String, String> userInfo) {
        if (userInfo == null || ObjectUtils.isEmpty(userInfo.get("uniqId"))) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
    }

    @Override
    public boolean isQestnrStarted(String qustnrTmplatId, String qestnrId) {
        return qestnrInfoQueryApi.isStarted(qustnrTmplatId, qestnrId, LocalDate.now());
    }

    @Override
    public Page<QustnrQesitmDTO> list(QustnrQesitmVO qustnrQesitmVO) {
        Pageable pageable = PageRequest.of(qustnrQesitmVO.getFirstIndex(), qustnrQesitmVO.getRecordCountPerPage());
        String searchCondition = qustnrQesitmVO.getSearchCondition();
        String searchKeyword = qustnrQesitmVO.getSearchKeyword();

        QQustnrQesitm qustnrQesitm = QQustnrQesitm.qustnrQesitm;
        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            // 설문제목은 설문관리 모듈이 소유하므로 제목이 일치하는 설문지ID 를 받아 조건으로 사용
            List<String> qestnrIds = qestnrInfoQueryApi.findQestnrIdsByTitleContaining(searchKeyword);
            if (qestnrIds.isEmpty()) {
                return new PageImpl<>(List.of(), pageable, 0);
            }
            where.and(qustnrQesitm.qustnrQesitmId.qestnrId.in(qestnrIds));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(qustnrQesitm.qestnCn.contains(searchKeyword));
        }

        Page<QustnrQesitmSummary> page = qustnrQesitmQueryApi.page(where, pageable,
                qustnrQesitm.qustnrQesitmId.qestnrId.desc(), qustnrQesitm.qustnrQesitmId.qustnrQesitmId.desc());
        return new PageImpl<>(toDTOs(page.getContent()), pageable, page.getTotalElements());
    }

    @Override
    public Page<QustnrQesitmDTO> listByQestnr(QustnrQesitmVO qustnrQesitmVO) {
        Pageable pageable = PageRequest.of(qustnrQesitmVO.getFirstIndex(), qustnrQesitmVO.getRecordCountPerPage());
        QQustnrQesitm qustnrQesitm = QQustnrQesitm.qustnrQesitm;
        Page<QustnrQesitmSummary> page = qustnrQesitmQueryApi.page(
                qustnrQesitm.qustnrQesitmId.qustnrTmplatId.eq(qustnrQesitmVO.getQustnrTmplatId())
                        .and(qustnrQesitm.qustnrQesitmId.qestnrId.eq(qustnrQesitmVO.getQestnrId())),
                pageable,
                qustnrQesitm.qustnrQesitmId.qestnrId.desc(), qustnrQesitm.qustnrQesitmId.qustnrQesitmId.desc());
        return new PageImpl<>(toDTOs(page.getContent()), pageable, page.getTotalElements());
    }

    @Override
    public QustnrQesitmDTO detail(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);
        // 목록 화면은 문항ID 만 전달하므로(설문템플릿ID·설문지ID 는 상세 조회 결과로 채움) 문항ID 로 조회한다.
        List<QustnrQesitmSummary> summaries = qustnrQesitmQueryApi.list(
                QQustnrQesitm.qustnrQesitm.qustnrQesitmId.qustnrQesitmId.eq(qustnrQesitmVO.getQustnrQesitmId()));
        return summaries.isEmpty() ? null : toDTOs(summaries).get(0);
    }

    @Transactional
    @Override
    public QustnrQesitmVO insert(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo) {
        try {
            String qustnrQesitmId = idgenService.getNextStringId();
            qustnrQesitmVO.setQustnrQesitmId(qustnrQesitmId);

            QustnrQesitm qustnrQesitm = EgovQustnrQesitmUtility.qustnrQesitmVOToEntity(qustnrQesitmVO);
            qustnrQesitm.setFrstRegistPnttm(LocalDateTime.now());
            qustnrQesitm.setFrstRegisterId(userInfo.get("uniqId"));
            qustnrQesitm.setLastUpdtPnttm(LocalDateTime.now());
            qustnrQesitm.setLastUpdusrId(userInfo.get("uniqId"));

            return EgovQustnrQesitmUtility.qustnrQesitmEntityToVO(repository.save(qustnrQesitm));
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public QustnrQesitmVO update(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo) {
        QustnrQesitmId qustnrQesitmId = new QustnrQesitmId();
        qustnrQesitmId.setQustnrTmplatId(qustnrQesitmVO.getQustnrTmplatId());
        qustnrQesitmId.setQestnrId(qustnrQesitmVO.getQestnrId());
        qustnrQesitmId.setQustnrQesitmId(qustnrQesitmVO.getQustnrQesitmId());

        return repository.findById(qustnrQesitmId)
                .map(item -> {
                    assertOwner(item.getFrstRegisterId(), userInfo);
                    return updateItem(item, qustnrQesitmVO, userInfo.get("uniqId"));
                })
                .map(repository::save)
                .map(EgovQustnrQesitmUtility::qustnrQesitmEntityToVO)
                .orElse(null);
    }

    @Transactional
    @Override
    public boolean delete(QustnrQesitmVO qustnrQesitmVO, Map<String, String> userInfo) {
        QustnrQesitmId qustnrQesitmId = new QustnrQesitmId();
        qustnrQesitmId.setQustnrTmplatId(qustnrQesitmVO.getQustnrTmplatId());
        qustnrQesitmId.setQestnrId(qustnrQesitmVO.getQestnrId());
        qustnrQesitmId.setQustnrQesitmId(qustnrQesitmVO.getQustnrQesitmId());

        return repository.findById(qustnrQesitmId)
                .map(result -> {
                    assertOwner(result.getFrstRegisterId(), userInfo);
                    // 하위 데이터(항목·응답결과)는 각 소유 모듈이 동기 리스너로 먼저 삭제
                    eventPublisher.publishEvent(new QustnrQesitmDeletingEvent(qustnrQesitmId.getQustnrTmplatId(),
                            qustnrQesitmId.getQestnrId(), qustnrQesitmId.getQustnrQesitmId()));
                    repository.delete(result);
                    return true;
                })
                .orElse(false);
    }

    private QustnrQesitm updateItem(QustnrQesitm qustnrQesitm, QustnrQesitmVO qustnrQesitmVO, String uniqId) {
        qustnrQesitm.setQestnSn(qustnrQesitmVO.getQestnSn());
        qustnrQesitm.setQestnTyCode(qustnrQesitmVO.getQestnTyCode());
        qustnrQesitm.setQestnCn(qustnrQesitmVO.getQestnCn());
        qustnrQesitm.setMxmmChoiseCo(qustnrQesitmVO.getMxmmChoiseCo());
        qustnrQesitm.setLastUpdtPnttm(LocalDateTime.now());
        qustnrQesitm.setLastUpdusrId(uniqId);
        return qustnrQesitm;
    }

    @Override
    public List<QustnrQesitmDTO> qustnrQusitmList(QustnrQesitmVO qustnrQesitmVO) {
        return toDTOs(qustnrQesitmQueryApi.listByQestnr(qustnrQesitmVO.getQustnrTmplatId(), qustnrQesitmVO.getQestnrId()));
    }

    private List<QustnrQesitmDTO> toDTOs(List<QustnrQesitmSummary> summaries) {
        Map<String, QestnrInfoSummary> qestnrInfos = qestnrInfoQueryApi.findByQestnrIds(
                summaries.stream().map(QustnrQesitmSummary::qestnrId).collect(Collectors.toSet()));
        return summaries.stream().map(summary -> {
            QestnrInfoSummary qestnrInfo = qestnrInfos.get(summary.qestnrId());
            String qustnrSj = qestnrInfo != null && qestnrInfo.qustnrSj() != null ? qestnrInfo.qustnrSj() : "";
            return new QustnrQesitmDTO(summary.qustnrTmplatId(), summary.qestnrId(), summary.qustnrQesitmId(),
                    qustnrSj, summary.qestnSn(), summary.qestnTyCode(), summary.qestnTyNm(), summary.qestnCn(),
                    summary.mxmmChoiseCo(), summary.frstRegistPnttm(), summary.frstRegisterId(),
                    summary.lastUpdtPnttm(), summary.lastUpdusrId(), summary.userNm());
        }).collect(Collectors.toList());
    }

    private void assertOwner(String frstRegisterId, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        if (!Objects.equals(uniqId, frstRegisterId)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
    }

}
