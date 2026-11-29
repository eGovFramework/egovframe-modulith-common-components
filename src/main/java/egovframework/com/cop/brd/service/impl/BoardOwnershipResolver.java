package egovframework.com.cop.brd.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.cop.brd.entity.QBbs;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 게시글 등록자 조회 (소유권 확인)
 */
@Component("brdBoardOwnershipResolver")
@RequiredArgsConstructor
public class BoardOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "board";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String bbsId = OwnershipResolver.key(keys, "bbsId");
        String nttId = OwnershipResolver.key(keys, "nttId");
        if (bbsId == null || nttId == null) {
            return Optional.empty();
        }
        QBbs bbs = QBbs.bbs;
        return Optional.ofNullable(queryFactory
                        .select(bbs.frstRegisterId)
                        .from(bbs)
                        .where(bbs.bbsId.bbsId.eq(bbsId)
                                .and(bbs.bbsId.nttId.eq(Long.valueOf(nttId)))
                                .and(bbs.useAt.eq("Y")))
                        .fetchFirst())
                // 익명 게시글은 작성자 식별자가 고정 문자열이라 본인 확인 불가
                .filter(ownerId -> !"annoymous".equals(ownerId));
    }

}
