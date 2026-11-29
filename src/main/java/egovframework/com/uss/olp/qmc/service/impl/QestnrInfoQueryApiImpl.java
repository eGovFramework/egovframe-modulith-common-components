package egovframework.com.uss.olp.qmc.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSort;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSummary;
import egovframework.com.uss.olp.qmc.entity.QQestnrInfo;
import egovframework.com.uss.olp.qmc.entity.QestnrInfo;
import egovframework.com.uss.olp.qtm.api.QustnrTmplatQueryApi;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("qmcQestnrInfoQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QestnrInfoQueryApiImpl extends EgovAbstractServiceImpl implements QestnrInfoQueryApi {

    private static final QQestnrInfo QESTNR_INFO = QQestnrInfo.qestnrInfo;

    private final JPAQueryFactory queryFactory;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService;
    private final QustnrTmplatQueryApi qustnrTmplatQueryApi;
    private final UserLookupApi userLookupApi;

    private static String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    private static String formatDateString(String dateStr) {
        LocalDate date = parseDate(dateStr);
        return date == null ? "" : date.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    }

    private static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDate.parse(dateStr.trim(), DateTimeFormatter.ofPattern("yyyyMMdd"));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @Override
    public Page<QestnrInfoSummary> search(String searchCondition, String searchKeyword, Pageable pageable, QestnrInfoSort sort) {
        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(QESTNR_INFO.qustnrSj.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            // 등록자명은 로그인 모듈이 소유하므로 이름이 일치하는 사용자의 고유ID 를 받아 조건으로 사용
            List<String> esntlIds = userLookupApi.findEsntlIdsByUserNmContaining(searchKeyword);
            if (esntlIds.isEmpty()) {
                return new PageImpl<>(List.of(), pageable, 0);
            }
            where.and(QESTNR_INFO.frstRegisterId.in(esntlIds));
        }
        OrderSpecifier<?> order = sort == QestnrInfoSort.QESTNR_ID_DESC
                ? QESTNR_INFO.qestnrInfoId.qestnrId.desc()
                : QESTNR_INFO.frstRegistPnttm.desc();

        List<QestnrInfo> results = select().where(where).orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        long total = Optional.ofNullable(queryFactory.select(QESTNR_INFO.count())
                .from(QESTNR_INFO)
                .where(where)
                .fetchOne()).orElse(0L);
        return new PageImpl<>(toSummaries(results), pageable, total);
    }

    @Override
    public Optional<QestnrInfoSummary> find(String qustnrTmplatId, String qestnrId) {
        return findOne(QESTNR_INFO.qestnrInfoId.qustnrTmplatId.eq(qustnrTmplatId)
                .and(QESTNR_INFO.qestnrInfoId.qestnrId.eq(qestnrId)));
    }

    /**
     * 설문관리 모듈 내부용: 설문지ID 만으로 조회 (설문관리 상세 화면)
     */
    public Optional<QestnrInfoSummary> findByQestnrId(String qestnrId) {
        return findOne(QESTNR_INFO.qestnrInfoId.qestnrId.eq(qestnrId));
    }

    @Override
    public Map<String, QestnrInfoSummary> findByQestnrIds(Collection<String> qestnrIds) {
        if (qestnrIds.isEmpty()) {
            return Map.of();
        }
        return toSummaries(select().where(QESTNR_INFO.qestnrInfoId.qestnrId.in(new HashSet<>(qestnrIds))).fetch())
                .stream()
                .collect(Collectors.toMap(QestnrInfoSummary::qestnrId, Function.identity(), (first, second) -> first));
    }

    @Override
    public List<String> findQestnrIdsByTitleContaining(String keyword) {
        return queryFactory.select(QESTNR_INFO.qestnrInfoId.qestnrId)
                .from(QESTNR_INFO)
                .where(QESTNR_INFO.qustnrSj.contains(keyword))
                .fetch();
    }

    @Override
    public boolean isOpen(String qustnrTmplatId, String qestnrId, LocalDate date) {
        QestnrInfo qestnrInfo = findEntity(qustnrTmplatId, qestnrId);
        if (qestnrInfo == null) {
            return false;
        }
        LocalDate begin = parseDate(qestnrInfo.getQustnrBgnde());
        LocalDate end = parseDate(qestnrInfo.getQustnrEndde());
        return begin != null && end != null && !date.isBefore(begin) && !date.isAfter(end);
    }

    @Override
    public boolean isStarted(String qustnrTmplatId, String qestnrId, LocalDate date) {
        QestnrInfo qestnrInfo = findEntity(qustnrTmplatId, qestnrId);
        LocalDate begin = qestnrInfo == null ? null : parseDate(qestnrInfo.getQustnrBgnde());
        return begin != null && !date.isBefore(begin);
    }

    private QestnrInfo findEntity(String qustnrTmplatId, String qestnrId) {
        return select().where(QESTNR_INFO.qestnrInfoId.qustnrTmplatId.eq(qustnrTmplatId)
                .and(QESTNR_INFO.qestnrInfoId.qestnrId.eq(qestnrId))).fetchOne();
    }

    private Optional<QestnrInfoSummary> findOne(Predicate predicate) {
        QestnrInfo qestnrInfo = select().where(predicate).fetchOne();
        return qestnrInfo == null ? Optional.empty() : Optional.of(toSummaries(List.of(qestnrInfo)).get(0));
    }

    private JPAQuery<QestnrInfo> select() {
        return queryFactory.selectFrom(QESTNR_INFO);
    }

    private List<QestnrInfoSummary> toSummaries(List<QestnrInfo> qestnrInfos) {
        if (qestnrInfos.isEmpty()) {
            return List.of();
        }
        Map<String, String> qustnrTrgetNames = cmmnDetailCodeLookupService.list("COM034").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));
        Map<String, String> qustnrTmplatTypes = qustnrTmplatQueryApi.findTypesByIds(qestnrInfos.stream()
                .map(qe -> qe.getQestnrInfoId().getQustnrTmplatId())
                .collect(Collectors.toSet()));
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(qestnrInfos.stream()
                .map(QestnrInfo::getFrstRegisterId)
                .collect(Collectors.toSet()));

        return qestnrInfos.stream().map(qe -> {
            String userNm = userNames.getOrDefault(qe.getFrstRegisterId(), "");
            String qustnrTmplatTy = Objects.requireNonNullElse(
                    qustnrTmplatTypes.get(qe.getQestnrInfoId().getQustnrTmplatId()), "");
            return new QestnrInfoSummary(
                    qe.getQestnrInfoId().getQustnrTmplatId(),
                    qe.getQestnrInfoId().getQestnrId(),
                    qe.getQustnrSj(),
                    qe.getQustnrPurps(),
                    qe.getQustnrWritingGuidanceCn(),
                    qe.getQustnrTrget(),
                    qustnrTrgetNames.getOrDefault(qe.getQustnrTrget(), ""),
                    formatDateString(qe.getQustnrBgnde()),
                    formatDateString(qe.getQustnrEndde()),
                    formatDate(qe.getFrstRegistPnttm()),
                    qe.getFrstRegisterId(),
                    formatDate(qe.getLastUpdtPnttm()),
                    qe.getLastUpdusrId(),
                    userNm,
                    qustnrTmplatTy
            );
        }).collect(Collectors.toList());
    }

}
