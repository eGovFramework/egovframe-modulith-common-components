package egovframework.com.cop.cmy.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.cop.cmy.entity.QCmmnty;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 커뮤니티 등록자 조회 (소유권 확인)
 */
@Component("cmyCommunityOwnershipResolver")
@RequiredArgsConstructor
public class CommunityOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "community";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String cmmntyId = OwnershipResolver.key(keys, "cmmntyId");
        if (cmmntyId == null) {
            return Optional.empty();
        }
        QCmmnty cmmnty = QCmmnty.cmmnty;
        return Optional.ofNullable(queryFactory
                .select(cmmnty.frstRegisterId)
                .from(cmmnty)
                .where(cmmnty.cmmntyId.eq(cmmntyId))
                .fetchFirst());
    }

}
