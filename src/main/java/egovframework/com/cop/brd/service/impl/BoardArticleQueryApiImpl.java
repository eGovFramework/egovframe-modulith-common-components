package egovframework.com.cop.brd.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cop.api.BoardArticle;
import egovframework.com.cop.api.BoardArticleQueryApi;
import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterScope;
import egovframework.com.cop.brd.entity.Bbs;
import egovframework.com.cop.brd.entity.QBbs;
import egovframework.com.uat.uia.api.UserLookupApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 게시글 조회 API 구현 (board 모듈의 공개 API 를 통합게시판 모듈이 구현)
 */
@Service("brdBoardArticleQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardArticleQueryApiImpl implements BoardArticleQueryApi {

    private static final QBbs BBS = QBbs.bbs;

    private final JPAQueryFactory queryFactory;
    private final BbsMasterApi bbsMasterApi;
    private final UserLookupApi userLookupApi;

    private static String text(Integer value) {
        return value == null ? null : String.valueOf(value);
    }

    private static String date(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Override
    public Optional<BoardArticle> findArticle(Long nttId) {
        List<Bbs> posts = queryFactory.selectFrom(BBS).where(BBS.bbsId.nttId.eq(nttId)).fetch();
        return toArticles(posts).stream().findFirst();
    }

    @Override
    public long countArticles() {
        return Optional.ofNullable(queryFactory.select(BBS.count()).from(BBS).where(BBS.useAt.eq("Y")).fetchOne()).orElse(0L);
    }

    @Override
    public Page<BoardArticle> findArticles(Pageable pageable) {
        List<Bbs> posts = queryFactory.selectFrom(BBS)
                .where(BBS.useAt.eq("Y"))
                .orderBy(BBS.bbsId.nttId.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return new PageImpl<>(toArticles(posts), pageable, countArticles());
    }

    private List<BoardArticle> toArticles(List<Bbs> posts) {
        if (posts.isEmpty()) {
            return List.of();
        }
        // 작성자명은 로그인 모듈, 게시판 정보는 게시판관리 모듈의 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(
                posts.stream().map(Bbs::getFrstRegisterId).collect(Collectors.toSet()));
        Map<String, BbsMasterDTO> masters = new HashMap<>();
        for (String bbsId : posts.stream().map(b -> b.getBbsId().getBbsId()).collect(Collectors.toSet())) {
            BbsMasterDTO master = bbsMasterApi.detail(BbsMasterScope.general(), bbsId);
            if (master != null) {
                masters.put(bbsId, master);
            }
        }

        return posts.stream().map(a -> {
            BbsMasterDTO c = masters.get(a.getBbsId().getBbsId());
            return new BoardArticle(
                    a.getBbsId().getNttId(),
                    a.getBbsId().getBbsId(),
                    text(a.getNttNo()),
                    a.getNttSj(),
                    a.getNttCn(),
                    a.getAnswerAt(),
                    text(a.getParntscttNo()),
                    text(a.getAnswerLc()),
                    text(a.getSortOrdr()),
                    text(a.getRdcnt()),
                    a.getUseAt(),
                    a.getNtceBgnde(),
                    a.getNtceEndde(),
                    a.getNtcrId(),
                    a.getNtcrNm(),
                    a.getPassword(),
                    a.getAtchFileId(),
                    a.getNoticeAt(),
                    a.getSjBoldAt(),
                    a.getSecretAt(),
                    date(a.getFrstRegistPnttm()),
                    a.getFrstRegisterId(),
                    userNames.getOrDefault(a.getFrstRegisterId(), a.getNtcrNm()),
                    date(a.getLastUpdtPnttm()),
                    a.getLastUpdusrId(),
                    c != null ? c.getBbsNm() : null,
                    c != null ? c.getBbsIntrcn() : null,
                    c != null ? c.getBbsTyCode() : null,
                    c != null ? c.getReplyPosblAt() : null,
                    c != null ? c.getFileAtchPosblAt() : null,
                    c != null ? c.getAtchPosblFileNumber() : null
            );
        }).collect(Collectors.toList());
    }

}
