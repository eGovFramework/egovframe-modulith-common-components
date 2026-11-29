package egovframework.com.uat.uia.api;

/**
 * 사용자 목록 조회 결과
 */
public record UserSummary(String userId, String userNm, String userSe, String groupId, String esntlId) {
}
