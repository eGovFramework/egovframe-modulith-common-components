package egovframework.com.uss.olp.qrm.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qrm.entity.QQustnrRespondInfo;
import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfo;
import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfoId;
import egovframework.com.uss.olp.qrm.repository.EgovQustnrRespondInfoRepository;
import egovframework.com.uss.olp.qrm.service.EgovQustnrRespondInfoService;
import egovframework.com.uss.olp.qrm.service.QustnrRespondInfoDTO;
import egovframework.com.uss.olp.qrm.service.QustnrRespondInfoVO;
import egovframework.com.uss.olp.qrm.util.EgovQustnrRespondInfoUtility;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("qrmEgovQustnrRespondInfoService")
public class EgovQustnrRespondInfoServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrRespondInfoService {

    private final EgovQustnrRespondInfoRepository repository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;
    private final UserLookupApi userLookupApi;

    public EgovQustnrRespondInfoServiceImpl(
            EgovQustnrRespondInfoRepository repository,
            @Qualifier("qustnrRespondManageIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService,
            QestnrInfoQueryApi qestnrInfoQueryApi,
            UserLookupApi userLookupApi) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.cmmnDetailCodeLookupService = cmmnDetailCodeLookupService;
        this.qestnrInfoQueryApi = qestnrInfoQueryApi;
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

    private Map<String, String> sexdstnCodeNames() {
        return cmmnDetailCodeLookupService.list("COM014").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));
    }

    private Map<String, String> occpTyCodeNames() {
        return cmmnDetailCodeLookupService.list("COM034").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));
    }

    @Override
    public Page<QustnrRespondInfoDTO> list(QustnrRespondInfoVO qustnrRespondInfoVO) {
        Pageable pageable = PageRequest.of(qustnrRespondInfoVO.getFirstIndex(), qustnrRespondInfoVO.getRecordCountPerPage());
        String searchCondition = qustnrRespondInfoVO.getSearchCondition();
        String searchKeyword = qustnrRespondInfoVO.getSearchKeyword();

        QQustnrRespondInfo qustnrRespondInfo = QQustnrRespondInfo.qustnrRespondInfo;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(qustnrRespondInfo.respondNm.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            // 등록자명은 로그인 모듈이 소유하므로 이름이 일치하는 사용자의 고유ID 를 받아 조건으로 사용
            List<String> esntlIds = userLookupApi.findEsntlIdsByUserNmContaining(searchKeyword);
            if (esntlIds.isEmpty()) {
                return new PageImpl<>(List.of(), pageable, 0);
            }
            where.and(qustnrRespondInfo.frstRegisterId.in(esntlIds));
        }
        return page(where, pageable);
    }

    @Override
    public Page<QustnrRespondInfoDTO> listByQestnr(QustnrRespondInfoVO qustnrRespondInfoVO) {
        Pageable pageable = PageRequest.of(qustnrRespondInfoVO.getFirstIndex(), qustnrRespondInfoVO.getRecordCountPerPage());
        QQustnrRespondInfo qustnrRespondInfo = QQustnrRespondInfo.qustnrRespondInfo;
        return page(qustnrRespondInfo.qustnrRespondInfoId.qustnrTmplatId.eq(qustnrRespondInfoVO.getQustnrTmplatId())
                .and(qustnrRespondInfo.qustnrRespondInfoId.qestnrId.eq(qustnrRespondInfoVO.getQestnrId())), pageable);
    }

    private Page<QustnrRespondInfoDTO> page(Predicate where, Pageable pageable) {
        QQustnrRespondInfo qustnrRespondInfo = QQustnrRespondInfo.qustnrRespondInfo;

        List<QustnrRespondInfo> results = queryFactory
                .selectFrom(qustnrRespondInfo)
                .where(where)
                .orderBy(qustnrRespondInfo.frstRegistPnttm.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(qustnrRespondInfo.count())
                        .from(qustnrRespondInfo)
                        .where(where)
                        .fetchOne()
        ).orElse(0L);

        return new PageImpl<>(toDTOs(results), pageable, total);
    }

    @Override
    public QustnrRespondInfoDTO detail(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo) {
        // 목록 화면은 응답자ID 만 전달하므로(설문템플릿ID·설문지ID 는 상세 조회 결과로 채움) 응답자ID 로 조회한다.
        QQustnrRespondInfo qustnrRespondInfo = QQustnrRespondInfo.qustnrRespondInfo;
        QustnrRespondInfo respondent = queryFactory
                .selectFrom(qustnrRespondInfo)
                .where(qustnrRespondInfo.qustnrRespondInfoId.qustnrRespondId.eq(qustnrRespondInfoVO.getQustnrRespondId()))
                .fetchFirst();
        if (respondent == null) {
            return null;
        }
        assertAuthenticated(userInfo);

        return toDTOs(List.of(respondent)).get(0);
    }

    private List<QustnrRespondInfoDTO> toDTOs(List<QustnrRespondInfo> respondents) {
        if (respondents.isEmpty()) {
            return List.of();
        }

        Map<String, String> sexdstnCodeNames = sexdstnCodeNames();
        Map<String, String> occpTyCodeNames = occpTyCodeNames();
        // 설문제목은 설문관리 모듈의 조회 API 로 가져온다.
        Map<String, QestnrInfoSummary> qestnrInfos = qestnrInfoQueryApi.findByQestnrIds(respondents.stream()
                .map(qrs -> qrs.getQustnrRespondInfoId().getQestnrId())
                .collect(Collectors.toSet()));
        // 등록자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(respondents.stream()
                .map(QustnrRespondInfo::getFrstRegisterId)
                .collect(Collectors.toSet()));

        return respondents.stream().map(qrs -> {
            QestnrInfoSummary qe = qestnrInfos.get(qrs.getQustnrRespondInfoId().getQestnrId());

            String qustnrSj = qe != null && qe.qustnrSj() != null ? qe.qustnrSj() : "";
            String sexCodeNm = sexdstnCodeNames.getOrDefault(qrs.getSexdstnCode(), "");
            String occpTyCodeNm = occpTyCodeNames.getOrDefault(qrs.getOccpTyCode(), "");
            String userNm = userNames.getOrDefault(qrs.getFrstRegisterId(), "");

            return new QustnrRespondInfoDTO(
                    qrs.getQustnrRespondInfoId().getQustnrTmplatId(),
                    qrs.getQustnrRespondInfoId().getQestnrId(),
                    qustnrSj,
                    qrs.getQustnrRespondInfoId().getQustnrRespondId(),
                    qrs.getSexdstnCode(),
                    sexCodeNm,
                    qrs.getOccpTyCode(),
                    occpTyCodeNm,
                    qrs.getRespondNm(),
                    qrs.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    qrs.getFrstRegisterId(),
                    qrs.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    qrs.getLastUpdusrId(),
                    userNm
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public QustnrRespondInfoVO insert(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo) {
        try {
            String qustnrRespondId = idgenService.getNextStringId();
            qustnrRespondInfoVO.setQustnrRespondId(qustnrRespondId);

            QustnrRespondInfo qustnrRespondInfo = EgovQustnrRespondInfoUtility.qustnrRespondInfoVOTOEntity(qustnrRespondInfoVO);
            qustnrRespondInfo.setFrstRegisterId(userInfo.get("uniqId"));
            qustnrRespondInfo.setLastUpdusrId(userInfo.get("uniqId"));
            qustnrRespondInfo.setFrstRegistPnttm(LocalDateTime.now());
            qustnrRespondInfo.setLastUpdtPnttm(LocalDateTime.now());

            return EgovQustnrRespondInfoUtility.qustnrRespondInfoEntityToVO(repository.save(qustnrRespondInfo));

        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public QustnrRespondInfoVO update(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo) {
        QustnrRespondInfoId qustnrRespondInfoId = new QustnrRespondInfoId();
        qustnrRespondInfoId.setQustnrTmplatId(qustnrRespondInfoVO.getQustnrTmplatId());
        qustnrRespondInfoId.setQestnrId(qustnrRespondInfoVO.getQestnrId());
        qustnrRespondInfoId.setQustnrRespondId(qustnrRespondInfoVO.getQustnrRespondId());

        return repository.findById(qustnrRespondInfoId)
                .map(item -> {
                    assertOwner(item.getFrstRegisterId(), userInfo);
                    return updateItem(item, qustnrRespondInfoVO, userInfo.get("uniqId"));
                })
                .map(repository::save)
                .map(EgovQustnrRespondInfoUtility::qustnrRespondInfoEntityToVO)
                .orElse(null);
    }

    @Transactional
    @Override
    public boolean delete(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo) {
        QustnrRespondInfoId qustnrRespondInfoId = new QustnrRespondInfoId();
        qustnrRespondInfoId.setQustnrTmplatId(qustnrRespondInfoVO.getQustnrTmplatId());
        qustnrRespondInfoId.setQestnrId(qustnrRespondInfoVO.getQestnrId());
        qustnrRespondInfoId.setQustnrRespondId(qustnrRespondInfoVO.getQustnrRespondId());

        return repository.findById(qustnrRespondInfoId)
                .map(result -> {
                    assertOwner(result.getFrstRegisterId(), userInfo);
                    repository.delete(result);
                    return true;
                })
                .orElse(false);
    }

    private QustnrRespondInfo updateItem(QustnrRespondInfo qustnrRespondInfo, QustnrRespondInfoVO qustnrRespondInfoVO, String uniqId) {
        qustnrRespondInfo.setSexdstnCode(qustnrRespondInfoVO.getSexdstnCode());
        qustnrRespondInfo.setOccpTyCode(qustnrRespondInfoVO.getOccpTyCode());
        qustnrRespondInfo.setRespondNm(qustnrRespondInfoVO.getRespondNm());
        qustnrRespondInfo.setLastUpdtPnttm(LocalDateTime.now());
        qustnrRespondInfo.setLastUpdusrId(uniqId);
        return qustnrRespondInfo;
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
