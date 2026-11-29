package egovframework.com.uss.olp.qrm.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.uss.olp.qrm.entity.QQustnrRespondInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 응답자 등록자 조회 (소유권 확인)
 */
@Component("qrmQustnrRespondInfoOwnershipResolver")
@RequiredArgsConstructor
public class QustnrRespondInfoOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "qustnrRespondInfo";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String qustnrRespondId = OwnershipResolver.key(keys, "qustnrRespondId");
        if (qustnrRespondId == null) {
            return Optional.empty();
        }
        QQustnrRespondInfo qustnrRespondInfo = QQustnrRespondInfo.qustnrRespondInfo;
        return Optional.ofNullable(queryFactory
                .select(qustnrRespondInfo.frstRegisterId)
                .from(qustnrRespondInfo)
                .where(qustnrRespondInfo.qustnrRespondInfoId.qustnrRespondId.eq(qustnrRespondId))
                .fetchFirst());
    }

}
