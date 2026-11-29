package egovframework.com.cop.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * 게시글 조회 API (검색 색인용). 다른 모듈은 COMTNBBS 를 직접 조회하지 않고 이 API 를 사용한다.
 */
public interface BoardArticleQueryApi {

    Optional<BoardArticle> findArticle(Long nttId);

    /**
     * 사용중(USE_AT = 'Y')인 게시글 수
     */
    long countArticles();

    /**
     * 사용중(USE_AT = 'Y')인 게시글 목록 (게시글ID 내림차순)
     */
    Page<BoardArticle> findArticles(Pageable pageable);

}
