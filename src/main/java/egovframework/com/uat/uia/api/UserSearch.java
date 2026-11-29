package egovframework.com.uat.uia.api;

/**
 * 사용자 목록 검색 조건. 값이 비어 있는 조건은 적용하지 않는다.
 *
 * @param userIdKeyword 사용자ID 포함
 * @param userNmKeyword 사용자명 포함
 * @param groupId       그룹ID 일치
 */
public record UserSearch(String userIdKeyword, String userNmKeyword, String groupId) {

    public static UserSearch none() {
        return new UserSearch(null, null, null);
    }
}
