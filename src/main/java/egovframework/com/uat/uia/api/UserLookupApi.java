package egovframework.com.uat.uia.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserLookupApi {

    Optional<UserBasicInfo> findByUserId(String userId);

    /**
     * @return 고유ID(ESNTL_ID) → 사용자명. 없는 고유ID 는 결과에서 빠진다.
     */
    Map<String, String> findUserNamesByEsntlIds(Collection<String> esntlIds);

    /**
     * 사용자명에 keyword 가 포함된 사용자의 고유ID(ESNTL_ID) 목록 (등록자명 검색용)
     */
    List<String> findEsntlIdsByUserNmContaining(String keyword);

    /**
     * 사용자명이 userNm 과 일치하는 사용자의 고유ID(ESNTL_ID) 목록 (작성자명 검색용)
     */
    List<String> findEsntlIdsByUserNm(String userNm);

    /**
     * 사용자 목록 (권한·로그인정책 관리 화면의 사용자 목록)
     */
    Page<UserSummary> searchUsers(UserSearch search, Pageable pageable, UserSort sort);

}
