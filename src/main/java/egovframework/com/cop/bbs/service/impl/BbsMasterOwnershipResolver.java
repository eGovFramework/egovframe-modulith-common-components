package egovframework.com.cop.bbs.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.cop.bbs.entity.QBbsMaster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 게시판(일반·블로그·커뮤니티 게시판 공통) 등록자 조회 (소유권 확인)
 */
@Component("bbsBbsMasterOwnershipResolver")
@RequiredArgsConstructor
public class BbsMasterOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "bbsMaster";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String bbsId = OwnershipResolver.key(keys, "bbsId");
        if (bbsId == null) {
            return Optional.empty();
        }
        QBbsMaster bbsMaster = QBbsMaster.bbsMaster;
        return Optional.ofNullable(queryFactory
                .select(bbsMaster.frstRegisterId)
                .from(bbsMaster)
                .where(bbsMaster.bbsId.eq(bbsId))
                .fetchFirst());
    }

}
