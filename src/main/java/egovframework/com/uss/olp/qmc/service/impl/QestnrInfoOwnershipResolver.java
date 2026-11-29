package egovframework.com.uss.olp.qmc.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.uss.olp.qmc.entity.QQestnrInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 설문지 등록자 조회 (소유권 확인)
 */
@Component("qmcQestnrInfoOwnershipResolver")
@RequiredArgsConstructor
public class QestnrInfoOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "qestnrInfo";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String qestnrId = OwnershipResolver.key(keys, "qestnrId");
        if (qestnrId == null) {
            return Optional.empty();
        }
        QQestnrInfo qestnrInfo = QQestnrInfo.qestnrInfo;
        return Optional.ofNullable(queryFactory
                .select(qestnrInfo.frstRegisterId)
                .from(qestnrInfo)
                .where(qestnrInfo.qestnrInfoId.qestnrId.eq(qestnrId))
                .fetchFirst());
    }

}
