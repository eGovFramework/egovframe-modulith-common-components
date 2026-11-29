package egovframework.com.cop.bls.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cmm.security.ownership.OwnershipResolver;
import egovframework.com.cop.bls.entity.QBlog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 블로그 등록자 조회 (소유권 확인)
 */
@Component("blsBlogOwnershipResolver")
@RequiredArgsConstructor
public class BlogOwnershipResolver implements OwnershipResolver {

    private final JPAQueryFactory queryFactory;

    @Override
    public String resource() {
        return "blog";
    }

    @Override
    public Optional<String> findOwnerId(Map<String, Object> keys) {
        String blogId = OwnershipResolver.key(keys, "blogId");
        if (blogId == null) {
            return Optional.empty();
        }
        QBlog blog = QBlog.blog;
        return Optional.ofNullable(queryFactory
                .select(blog.frstRegisterId)
                .from(blog)
                .where(blog.blogId.eq(blogId))
                .fetchFirst());
    }

}
