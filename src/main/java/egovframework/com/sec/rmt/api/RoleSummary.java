package egovframework.com.sec.rmt.api;

/**
 * 롤 조회 결과
 */
public record RoleSummary(String roleCode, String roleNm, String rolePttrn, String roleDc, String roleTy,
                          String roleSort) {
}
