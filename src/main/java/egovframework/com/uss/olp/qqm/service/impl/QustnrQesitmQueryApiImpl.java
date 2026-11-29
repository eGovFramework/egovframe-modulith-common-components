package egovframework.com.uss.olp.qqm.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmQueryApi;
import egovframework.com.uss.olp.qqm.api.QustnrQesitmSummary;
import egovframework.com.uss.olp.qqm.entity.QQustnrQesitm;
import egovframework.com.uss.olp.qqm.entity.QustnrQesitm;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("qqmQustnrQesitmQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QustnrQesitmQueryApiImpl extends EgovAbstractServiceImpl implements QustnrQesitmQueryApi {

    static final QQustnrQesitm QUSTNR_QESITM = QQustnrQesitm.qustnrQesitm;

    private final JPAQueryFactory queryFactory;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService;
    private final UserLookupApi userLookupApi;

    private static Predicate byQestnr(String qustnrTmplatId, String qestnrId) {
        return QUSTNR_QESITM.qustnrQesitmId.qustnrTmplatId.eq(qustnrTmplatId)
                .and(QUSTNR_QESITM.qustnrQesitmId.qestnrId.eq(qestnrId));
    }

    private static String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Override
    public List<QustnrQesitmSummary> listByQestnr(String qustnrTmplatId, String qestnrId) {
        return list(byQestnr(qustnrTmplatId, qestnrId), QUSTNR_QESITM.qestnSn.asc());
    }

    @Override
    public Page<QustnrQesitmSummary> search(String qustnrTmplatId, String qestnrId, String searchCondition,
                                            String searchKeyword, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder(byQestnr(qustnrTmplatId, qestnrId));
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(QUSTNR_QESITM.qestnCn.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            // 등록자명은 로그인 모듈이 소유하므로 이름이 일치하는 사용자의 고유ID 를 받아 조건으로 사용
            List<String> esntlIds = userLookupApi.findEsntlIdsByUserNmContaining(searchKeyword);
            if (esntlIds.isEmpty()) {
                return new PageImpl<>(List.of(), pageable, 0);
            }
            where.and(QUSTNR_QESITM.frstRegisterId.in(esntlIds));
        }
        return page(where, pageable,
                QUSTNR_QESITM.qustnrQesitmId.qestnrId.desc(), QUSTNR_QESITM.qustnrQesitmId.qustnrQesitmId.desc());
    }

    @Override
    public Map<String, QustnrQesitmSummary> findByQesitmIds(Collection<String> qustnrQesitmIds) {
        if (qustnrQesitmIds.isEmpty()) {
            return Map.of();
        }
        return list(QUSTNR_QESITM.qustnrQesitmId.qustnrQesitmId.in(new HashSet<>(qustnrQesitmIds))).stream()
                .collect(Collectors.toMap(QustnrQesitmSummary::qustnrQesitmId, Function.identity(), (first, second) -> first));
    }

    /**
     * 설문문항 모듈 내부용 목록 조회
     */
    List<QustnrQesitmSummary> list(Predicate where, OrderSpecifier<?>... order) {
        return toSummaries(select().where(where).orderBy(order).fetch());
    }

    /**
     * 설문문항 모듈 내부용 페이지 조회
     */
    Page<QustnrQesitmSummary> page(Predicate where, Pageable pageable, OrderSpecifier<?>... order) {
        List<QustnrQesitm> results = select().where(where).orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        long total = Optional.ofNullable(queryFactory.select(QUSTNR_QESITM.count())
                .from(QUSTNR_QESITM)
                .where(where)
                .fetchOne()).orElse(0L);
        return new PageImpl<>(toSummaries(results), pageable, total);
    }

    private JPAQuery<QustnrQesitm> select() {
        return queryFactory.selectFrom(QUSTNR_QESITM);
    }

    private List<QustnrQesitmSummary> toSummaries(List<QustnrQesitm> qustnrQesitms) {
        if (qustnrQesitms.isEmpty()) {
            return List.of();
        }
        Map<String, String> qestnTyCodeNames = cmmnDetailCodeLookupService.list("COM018").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(qustnrQesitms.stream()
                .map(QustnrQesitm::getFrstRegisterId)
                .collect(Collectors.toSet()));
        return qustnrQesitms.stream().map(qqm -> {
            String userNm = userNames.getOrDefault(qqm.getFrstRegisterId(), "");
            return new QustnrQesitmSummary(
                    qqm.getQustnrQesitmId().getQustnrTmplatId(),
                    qqm.getQustnrQesitmId().getQestnrId(),
                    qqm.getQustnrQesitmId().getQustnrQesitmId(),
                    qqm.getQestnSn(),
                    qqm.getQestnTyCode(),
                    qestnTyCodeNames.getOrDefault(qqm.getQestnTyCode(), ""),
                    qqm.getQestnCn(),
                    qqm.getMxmmChoiseCo(),
                    formatDate(qqm.getFrstRegistPnttm()),
                    qqm.getFrstRegisterId(),
                    formatDate(qqm.getLastUpdtPnttm()),
                    qqm.getLastUpdusrId(),
                    userNm
            );
        }).collect(Collectors.toList());
    }

}
