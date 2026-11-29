package egovframework.com.uss.olp.qqm.service.impl;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qqm.entity.QQustnrQesitm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/**
 * 설문문항 등록자 조회 (소유권 확인). 설문이 시작된 후에는 등록자도 수정·삭제할 수 없다.
 */
@Component("qqmQustnrQesitmOwnershipResolver")
@RequiredArgsConstructor
public class QustnrQesitmOwnershipResolver implements OwnershipResolver {

    private static final String STARTED_MESSAGE_CODE = "fail.qustnrStarted.msg";

    private final JPAQueryFactory queryFactory;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    @Override
    public String resource() {
        return "qustnrQesitm";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String qustnrQesitmId = OwnershipResolver.key(keys, "qustnrQesitmId");
        if (qustnrQesitmId == null) {
            return Optional.empty();
        }
        QQustnrQesitm qustnrQesitm = QQustnrQesitm.qustnrQesitm;
        return Optional.ofNullable(queryFactory
                .select(qustnrQesitm.frstRegisterId)
                .from(qustnrQesitm)
                .where(qustnrQesitm.qustnrQesitmId.qustnrQesitmId.eq(qustnrQesitmId))
                .fetchFirst());
    }

    @Override
    public Optional<String> findLockedMessageCode(Map<String, Object> keys) {
        String qustnrQesitmId = OwnershipResolver.key(keys, "qustnrQesitmId");
        if (qustnrQesitmId == null) {
            return Optional.empty();
        }
        QQustnrQesitm qustnrQesitm = QQustnrQesitm.qustnrQesitm;
        Tuple qestnr = queryFactory
                .select(qustnrQesitm.qustnrQesitmId.qustnrTmplatId, qustnrQesitm.qustnrQesitmId.qestnrId)
                .from(qustnrQesitm)
                .where(qustnrQesitm.qustnrQesitmId.qustnrQesitmId.eq(qustnrQesitmId))
                .fetchFirst();
        if (qestnr == null || !qestnrInfoQueryApi.isStarted(qestnr.get(qustnrQesitm.qustnrQesitmId.qustnrTmplatId),
                qestnr.get(qustnrQesitm.qustnrQesitmId.qestnrId), LocalDate.now())) {
            return Optional.empty();
        }
        return Optional.of(STARTED_MESSAGE_CODE);
    }

}
