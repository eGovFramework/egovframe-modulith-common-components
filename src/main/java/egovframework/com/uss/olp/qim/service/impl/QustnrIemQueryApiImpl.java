package egovframework.com.uss.olp.qim.service.impl;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qim.api.QustnrIemQueryApi;
import egovframework.com.uss.olp.qim.api.QustnrIemSummary;
import egovframework.com.uss.olp.qim.entity.QQustnrIem;
import egovframework.com.uss.olp.qim.entity.QustnrIem;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("qimQustnrIemQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QustnrIemQueryApiImpl implements QustnrIemQueryApi {

    static final QQustnrIem QUSTNR_IEM = QQustnrIem.qustnrIem;

    private final JPAQueryFactory queryFactory;
    private final UserLookupApi userLookupApi;

    private static String formatDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Override
    public List<QustnrIemSummary> listByQestnr(String qustnrTmplatId, String qestnrId) {
        return toSummaries(select()
                .where(QUSTNR_IEM.qustnrIemId.qustnrTmplatId.eq(qustnrTmplatId)
                        .and(QUSTNR_IEM.qustnrIemId.qestnrId.eq(qestnrId)))
                .orderBy(QUSTNR_IEM.qustnrIemId.qustnrQesitmId.asc(), QUSTNR_IEM.iemSn.asc())
                .fetch());
    }

    /**
     * 설문항목 모듈 내부용 목록 조회
     */
    List<QustnrIemSummary> list(Predicate where, OrderSpecifier<?>... order) {
        return toSummaries(select().where(where).orderBy(order).fetch());
    }

    /**
     * 설문항목 모듈 내부용 페이지 조회
     */
    Page<QustnrIemSummary> page(Predicate where, Pageable pageable, OrderSpecifier<?>... order) {
        List<QustnrIem> results = select().where(where).orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        long total = Optional.ofNullable(queryFactory.select(QUSTNR_IEM.count())
                .from(QUSTNR_IEM)
                .where(where)
                .fetchOne()).orElse(0L);
        return new PageImpl<>(toSummaries(results), pageable, total);
    }

    private JPAQuery<QustnrIem> select() {
        return queryFactory.selectFrom(QUSTNR_IEM);
    }

    private List<QustnrIemSummary> toSummaries(List<QustnrIem> qustnrIems) {
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(qustnrIems.stream()
                .map(QustnrIem::getFrstRegisterId)
                .collect(Collectors.toSet()));
        return qustnrIems.stream().map(qim -> {
            String userNm = userNames.getOrDefault(qim.getFrstRegisterId(), "");
            return new QustnrIemSummary(
                    qim.getQustnrIemId().getQustnrTmplatId(),
                    qim.getQustnrIemId().getQestnrId(),
                    qim.getQustnrIemId().getQustnrQesitmId(),
                    qim.getQustnrIemId().getQustnrIemId(),
                    qim.getIemSn(),
                    qim.getIemCn(),
                    qim.getEtcAnswerAt(),
                    formatDate(qim.getFrstRegistPnttm()),
                    qim.getFrstRegisterId(),
                    formatDate(qim.getLastUpdtPnttm()),
                    qim.getLastUpdusrId(),
                    userNm
            );
        }).collect(Collectors.toList());
    }

}
