package egovframework.com.uss.olp.qtm.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.uss.olp.qtm.entity.QQustnrTmplat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 설문템플릿 등록자 조회 (소유권 확인)
 */
@Component("qtmQustnrTmplatOwnershipResolver")
@RequiredArgsConstructor
public class QustnrTmplatOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "qustnrTmplat";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String qustnrTmplatId = OwnershipResolver.key(keys, "qustnrTmplatId");
        if (qustnrTmplatId == null) {
            return Optional.empty();
        }
        QQustnrTmplat qustnrTmplat = QQustnrTmplat.qustnrTmplat;
        return Optional.ofNullable(queryFactory
                .select(qustnrTmplat.frstRegisterId)
                .from(qustnrTmplat)
                .where(qustnrTmplat.qustnrTmplatId.eq(qustnrTmplatId))
                .fetchFirst());
    }

}
