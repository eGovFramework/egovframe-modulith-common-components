package egovframework.com.uss.olp.qim.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qim.api.QustnrIemSummary;
import egovframework.com.uss.olp.qim.entity.QQustnrIem;
import egovframework.com.uss.olp.qim.entity.QustnrIem;
import egovframework.com.uss.olp.qim.entity.QustnrIemId;
import egovframework.com.uss.olp.qim.repository.EgovQusntrItemRepository;
import egovframework.com.uss.olp.qim.service.EgovQustnrItemService;
import egovframework.com.uss.olp.qim.service.QustnrIemDTO;
import egovframework.com.uss.olp.qim.service.QustnrIemVO;
import egovframework.com.uss.olp.qim.util.EgovQusntrItemUtility;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmQueryApi;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmSummary;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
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

@Service("qimEgovQustnrItemService")
public class EgovQustnrItemServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrItemService {

    private final EgovQusntrItemRepository repository;
    private final EgovIdGnrService idgenService;
    private final QustnrIemQueryApiImpl qustnrIemQueryApi;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;
    private final QustnrQesitmQueryApi qustnrQesitmQueryApi;
    private final UserLookupApi userLookupApi;

    public EgovQustnrItemServiceImpl(
            EgovQusntrItemRepository repository,
            @Qualifier("egovQustnrItemManageIdGnrService") EgovIdGnrService idgenService,
            QustnrIemQueryApiImpl qustnrIemQueryApi,
            QestnrInfoQueryApi qestnrInfoQueryApi,
            QustnrQesitmQueryApi qustnrQesitmQueryApi,
            UserLookupApi userLookupApi
    ) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.qustnrIemQueryApi = qustnrIemQueryApi;
        this.qestnrInfoQueryApi = qestnrInfoQueryApi;
        this.qustnrQesitmQueryApi = qustnrQesitmQueryApi;
        this.userLookupApi = userLookupApi;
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
    public Page<QustnrIemDTO> list(QustnrIemVO qustnrIemVO) {
        Pageable pageable = PageRequest.of(qustnrIemVO.getFirstIndex(), qustnrIemVO.getRecordCountPerPage());
        String searchCondition = qustnrIemVO.getSearchCondition();
        String searchKeyword = qustnrIemVO.getSearchKeyword();

        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(qustnrIem.iemCn.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            // 등록자명은 로그인 모듈이 소유하므로 이름이 일치하는 사용자의 고유ID 를 받아 조건으로 사용
            List<String> esntlIds = userLookupApi.findEsntlIdsByUserNmContaining(searchKeyword);
            if (esntlIds.isEmpty()) {
                return new PageImpl<>(List.of(), pageable, 0);
            }
            where.and(qustnrIem.frstRegisterId.in(esntlIds));
        }
        return page(where, pageable);
    }

    @Override
    public Page<QustnrIemDTO> listByQesitm(QustnrIemVO qustnrIemVO) {
        Pageable pageable = PageRequest.of(qustnrIemVO.getFirstIndex(), qustnrIemVO.getRecordCountPerPage());
        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        return page(qustnrIem.qustnrIemId.qustnrTmplatId.eq(qustnrIemVO.getQustnrTmplatId())
                .and(qustnrIem.qustnrIemId.qestnrId.eq(qustnrIemVO.getQestnrId()))
                .and(qustnrIem.qustnrIemId.qustnrQesitmId.eq(qustnrIemVO.getQustnrQesitmId())), pageable);
    }

    private Page<QustnrIemDTO> page(Predicate where, Pageable pageable) {
        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        Page<QustnrIemSummary> page = qustnrIemQueryApi.page(where, pageable, qustnrIem.qustnrIemId.qestnrId.desc(),
                qustnrIem.qustnrIemId.qustnrQesitmId.desc(), qustnrIem.qustnrIemId.qustnrIemId.desc());
        return new PageImpl<>(toDTOs(page.getContent()), pageable, page.getTotalElements());
    }

    @Override
    public QustnrIemDTO detail(QustnrIemVO qustnrIemVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);
        // 목록 화면은 항목ID 만 전달하므로(설문템플릿ID·설문지ID·문항ID 는 상세 조회 결과로 채움) 항목ID 로 조회한다.
        List<QustnrIemDTO> results = toDTOs(qustnrIemQueryApi.list(
                QQustnrIem.qustnrIem.qustnrIemId.qustnrIemId.eq(qustnrIemVO.getQustnrIemId())));
        return results.isEmpty() ? null : results.get(0);
    }

    private List<QustnrIemDTO> toDTOs(List<QustnrIemSummary> summaries) {
        Map<String, QestnrInfoSummary> qestnrInfos = qestnrInfoQueryApi.findByQestnrIds(
                summaries.stream().map(QustnrIemSummary::qestnrId).collect(Collectors.toSet()));
        Map<String, QustnrQesitmSummary> qustnrQesitms = qustnrQesitmQueryApi.findByQesitmIds(
                summaries.stream().map(QustnrIemSummary::qustnrQesitmId).collect(Collectors.toSet()));
        return summaries.stream().map(summary -> {
            QestnrInfoSummary qestnrInfo = qestnrInfos.get(summary.qestnrId());
            QustnrQesitmSummary qustnrQesitm = qustnrQesitms.get(summary.qustnrQesitmId());
            String qustnrSj = qestnrInfo != null && qestnrInfo.qustnrSj() != null ? qestnrInfo.qustnrSj() : "";
            String qestnCn = qustnrQesitm != null && qustnrQesitm.qestnCn() != null ? qustnrQesitm.qestnCn() : "";
            return new QustnrIemDTO(summary.qustnrTmplatId(), summary.qestnrId(), qustnrSj,
                    summary.qustnrQesitmId(), qestnCn, summary.qustnrIemId(), summary.iemSn(), summary.iemCn(),
                    summary.etcAnswerAt(), summary.frstRegistPnttm(), summary.frstRegisterId(),
                    summary.lastUpdtPnttm(), summary.lastUpdusrId(), summary.userNm());
        }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public QustnrIemVO insert(QustnrIemVO qustnrIemVO, Map<String, String> userInfo) {
        try {
            String itemId = idgenService.getNextStringId();
            qustnrIemVO.setQustnrIemId(itemId);
            QustnrIem qustnrIem = EgovQusntrItemUtility.qustnrIemVOToEntity(qustnrIemVO);
            qustnrIem.setFrstRegistPnttm(LocalDateTime.now());
            qustnrIem.setFrstRegisterId(userInfo.get("uniqId"));
            qustnrIem.setLastUpdtPnttm(LocalDateTime.now());
            qustnrIem.setLastUpdusrId(userInfo.get("uniqId"));
            return EgovQusntrItemUtility.qustnrIemEntityToVO(repository.save(qustnrIem));
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public QustnrIemVO update(QustnrIemVO qustnrIemVO, Map<String, String> userInfo) {
        QustnrIemId qustnrIemId = new QustnrIemId();
        qustnrIemId.setQustnrTmplatId(qustnrIemVO.getQustnrTmplatId());
        qustnrIemId.setQestnrId(qustnrIemVO.getQestnrId());
        qustnrIemId.setQustnrQesitmId(qustnrIemVO.getQustnrQesitmId());
        qustnrIemId.setQustnrIemId(qustnrIemVO.getQustnrIemId());

        return repository.findById(qustnrIemId)
                .map(existingItem -> {
                    assertOwner(existingItem.getFrstRegisterId(), userInfo);
                    return updateExistingItem(existingItem, qustnrIemVO, userInfo.get("uniqId"));
                })
                .map(repository::save)
                .map(EgovQusntrItemUtility::qustnrIemEntityToVO)
                .orElse(null);
    }

    @Transactional
    @Override
    public boolean delete(QustnrIemVO qustnrIemVO, Map<String, String> userInfo) {
        QustnrIemId qustnrIemId = new QustnrIemId();
        qustnrIemId.setQustnrTmplatId(qustnrIemVO.getQustnrTmplatId());
        qustnrIemId.setQestnrId(qustnrIemVO.getQestnrId());
        qustnrIemId.setQustnrQesitmId(qustnrIemVO.getQustnrQesitmId());
        qustnrIemId.setQustnrIemId(qustnrIemVO.getQustnrIemId());

        return repository.findById(qustnrIemId)
                .map(result -> {
                    assertOwner(result.getFrstRegisterId(), userInfo);
                    repository.delete(result);
                    return true;
                })
                .orElse(false);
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

    private QustnrIem updateExistingItem(QustnrIem existingItem, QustnrIemVO qustnrIemVO, String uniqId) {
        existingItem.setIemSn(qustnrIemVO.getIemSn());
        existingItem.setIemCn(qustnrIemVO.getIemCn());
        existingItem.setLastUpdtPnttm(LocalDateTime.now());
        existingItem.setLastUpdusrId(uniqId);
        return existingItem;
    }

}
