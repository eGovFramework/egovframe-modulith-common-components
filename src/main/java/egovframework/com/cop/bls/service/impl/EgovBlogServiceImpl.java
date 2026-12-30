package egovframework.com.cop.bls.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.bls.entity.Blog;
import egovframework.com.cop.bls.entity.QBlog;
import egovframework.com.cop.bls.repository.EgovBlogRepository;
import egovframework.com.cop.bls.repository.EgovBlogUserRepository;
import egovframework.com.cop.bls.service.BlogDTO;
import egovframework.com.cop.bls.service.BlogUserVO;
import egovframework.com.cop.bls.service.BlogVO;
import egovframework.com.cop.bls.service.EgovBlogService;
import egovframework.com.cop.bls.util.EgovBlogUtility;
import egovframework.com.uat.uia.api.UserLookupApi;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service("blsEgovBlogService")
public class EgovBlogServiceImpl extends EgovAbstractServiceImpl implements EgovBlogService {

    private final EgovBlogRepository repository;
    private final EgovBlogUserRepository userRepository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final BbsMasterApi bbsMasterApi;
    private final UserLookupApi userLookupApi;

    public EgovBlogServiceImpl(
            EgovBlogRepository repository,
            EgovBlogUserRepository userRepository,
            @Qualifier("egovBlogIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            BbsMasterApi bbsMasterApi,
            UserLookupApi userLookupApi
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.bbsMasterApi = bbsMasterApi;
        this.userLookupApi = userLookupApi;
    }

    private static BlogDTO toDTO(Blog item, String userNm, String tmplatNm) {
        return new BlogDTO(
                item.getBlogId(),
                item.getBlogNm(),
                item.getBlogIntrcn(),
                item.getUseAt(),
                item.getRegistSeCode(),
                item.getTmplatId(),
                item.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                item.getFrstRegisterId(),
                item.getLastUpdtPnttm() != null
                        ? item.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        : "",
                item.getLastUpdusrId(),
                userNm,
                tmplatNm
        );
    }

    @Override
    public Page<BlogDTO> list(BlogVO blogVO) {
        Pageable pageable = PageRequest.of(blogVO.getFirstIndex(), blogVO.getRecordCountPerPage());
        String searchCondition = blogVO.getSearchCondition();
        String searchKeyword = blogVO.getSearchKeyword();

        QBlog blog = QBlog.blog;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(blog.blogNm.contains(searchKeyword));
        }

        List<Blog> results = queryFactory
                .selectFrom(blog)
                .where(where)
                .orderBy(blog.frstRegistPnttm.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(blog.count())
                        .from(blog)
                        .where(where)
                        .fetchOne()
        ).orElse(0L);

        // 등록자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(
                results.stream().map(Blog::getFrstRegisterId).collect(Collectors.toSet()));
        // 템플릿명은 게시판관리 모듈의 템플릿 조회 API 로 가져온다.
        Map<String, String> templateNames = bbsMasterApi.findTemplateNames(
                results.stream().map(Blog::getTmplatId).collect(Collectors.toSet()));
        List<BlogDTO> content = results.stream()
                .map(item -> toDTO(item, userNames.getOrDefault(item.getFrstRegisterId(), ""),
                        Objects.requireNonNullElse(templateNames.get(item.getTmplatId()), "")))
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public BlogDTO detail(BlogVO blogVO) {
        QBlog blog = QBlog.blog;
        Blog item = queryFactory
                .selectFrom(blog)
                .where(blog.blogId.eq(blogVO.getBlogId()))
                .fetchOne();

        if (item == null) {
            return null;
        }

        // 조회 API 는 빈 결과로 Map.of() 를 반환하므로 null 키로 조회하지 않는다.
        String frstRegisterId = item.getFrstRegisterId();
        String userNm = frstRegisterId == null ? "" : userLookupApi.findUserNamesByEsntlIds(List.of(frstRegisterId))
                .getOrDefault(frstRegisterId, "");
        // 템플릿은 게시판관리 모듈이 소유하므로 템플릿명을 조회 API 로 가져온다.
        String tmplatId = item.getTmplatId();
        String tmplatNm = tmplatId == null ? "" : Objects.requireNonNullElse(
                bbsMasterApi.findTemplateNames(List.of(tmplatId)).get(tmplatId), "");
        return toDTO(item, userNm, tmplatNm);
    }

    @Transactional
    @Override
    public BlogVO insert(BlogVO blogVO, Map<String, String> userInfo) {
        try {
            String blogId = idgenService.getNextStringId();

            blogVO.setBlogId(blogId);
            blogVO.setRegistSeCode("REGC02");
            blogVO.setFrstRegistPnttm(LocalDateTime.now());
            blogVO.setFrstRegisterId(userInfo.get("uniqId"));
            blogVO.setLastUpdtPnttm(LocalDateTime.now());
            blogVO.setLastUpdusrId(userInfo.get("uniqId"));
            Blog blog = repository.save(EgovBlogUtility.blogVOToEntity(blogVO));

            BlogUserVO blogUserVO = getBlogUserVO(blogId, userInfo.get("uniqId"));
            userRepository.save(EgovBlogUtility.blogUserVOToEntity(blogUserVO));

            return EgovBlogUtility.blogEntityToVO(blog);
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public BlogVO update(BlogVO blogVO, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        return repository.findById(blogVO.getBlogId())
                .map(result -> {
                    // 소유자만 수정 가능
                    if (!Objects.equals(uniqId, result.getFrstRegisterId())) {
                        throw new IllegalStateException("수정 권한이 없습니다.");
                    }
                    result.setBlogNm(blogVO.getBlogNm());
                    result.setBlogIntrcn(blogVO.getBlogIntrcn());
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(uniqId);
                    return repository.save(result);
                })
                .map(EgovBlogUtility::blogEntityToVO).orElse(null);
    }

    private BlogUserVO getBlogUserVO(String blogId, String uniqId) {
        BlogUserVO blogUserVO = new BlogUserVO();
        blogUserVO.setBlogId(blogId);
        blogUserVO.setEmplyrId(uniqId);
        blogUserVO.setMngrAt("Y");
        blogUserVO.setMberSttus("P");
        blogUserVO.setSbscrbDe(LocalDateTime.now());
        blogUserVO.setUseAt("Y");
        blogUserVO.setFrstRegistPnttm(LocalDateTime.now());
        blogUserVO.setFrstRegisterId(uniqId);
        blogUserVO.setLastUpdtPnttm(LocalDateTime.now());
        blogUserVO.setLastUpdusrId(uniqId);
        return blogUserVO;
    }

}
