package egovframework.com.uss.olp.qim.service.impl;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.uss.olp.qim.entity.QQustnrIem;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/**
 * 설문항목 등록자 조회 (소유권 확인). 설문이 시작된 후에는 등록자도 수정·삭제할 수 없다.
 */
@Component("qimQustnrIemOwnershipResolver")
@RequiredArgsConstructor
public class QustnrIemOwnershipResolver implements OwnershipResolver {

    private static final String STARTED_MESSAGE_CODE = "fail.qustnrStarted.msg";

    private final JPAQueryFactory queryFactory;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;

    @Override
    public String resource() {
        return "qustnrIem";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String qustnrIemId = OwnershipResolver.key(keys, "qustnrIemId");
        if (qustnrIemId == null) {
            return Optional.empty();
        }
        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        return Optional.ofNullable(queryFactory
                .select(qustnrIem.frstRegisterId)
                .from(qustnrIem)
                .where(qustnrIem.qustnrIemId.qustnrIemId.eq(qustnrIemId))
                .fetchFirst());
    }

    @Override
    public Optional<String> findLockedMessageCode(Map<String, Object> keys) {
        String qustnrIemId = OwnershipResolver.key(keys, "qustnrIemId");
        if (qustnrIemId == null) {
            return Optional.empty();
        }
        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        Tuple qestnr = queryFactory
                .select(qustnrIem.qustnrIemId.qustnrTmplatId, qustnrIem.qustnrIemId.qestnrId)
                .from(qustnrIem)
                .where(qustnrIem.qustnrIemId.qustnrIemId.eq(qustnrIemId))
                .fetchFirst();
        if (qestnr == null || !qestnrInfoQueryApi.isStarted(qestnr.get(qustnrIem.qustnrIemId.qustnrTmplatId),
                qestnr.get(qustnrIem.qustnrIemId.qestnrId), LocalDate.now())) {
            return Optional.empty();
        }
        return Optional.of(STARTED_MESSAGE_CODE);
    }

}
