package egovframework.com.cop.bbs.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.Map;

/**
 * 게시판(마스터) API. 다른 모듈은 COMTNBBSMASTER, COMTNBBSMASTEROPTN, COMTNTMPLATINFO 를 직접 다루지 않고 이 API 를 사용한다.
 */
public interface BbsMasterApi {

    /**
     * @param searchCondition 1: 게시판명, 2: 게시판소개
     */
    Page<BbsMasterDTO> list(BbsMasterScope scope, String searchCondition, String searchKeyword, Pageable pageable);

    BbsMasterDTO detail(BbsMasterScope scope, String bbsId);

    /**
     * @return 등록한 게시판ID, 실패 시 null
     */
    String insert(BbsMasterCommand command, String uniqId);

    /**
     * 등록자만 수정할 수 있다.
     *
     * @return 수정 여부 (대상 게시판이 없으면 false)
     * @throws IllegalStateException 인증 정보가 없거나 등록자가 아닌 경우
     */
    boolean update(BbsMasterCommand command, String uniqId);

    /**
     * @return 게시판 옵션, 없으면 null
     */
    BbsMasterOptnVO findOption(String bbsId);

    /**
     * 사용중(USE_AT = 'Y')인 게시판인지 여부
     */
    boolean isInUse(String bbsId);

    /**
     * @return 게시판ID → 게시판명
     */
    Map<String, String> findNames(Collection<String> bbsIds);

    /**
     * @return 템플릿ID → 템플릿명
     */
    Map<String, String> findTemplateNames(Collection<String> tmplatIds);

}
