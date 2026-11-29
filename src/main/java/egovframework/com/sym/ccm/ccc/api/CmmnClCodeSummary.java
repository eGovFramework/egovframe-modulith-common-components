package egovframework.com.sym.ccm.ccc.api;

import java.time.LocalDateTime;

/**
 * 공통분류코드 조회 결과
 */
public record CmmnClCodeSummary(String clCode, String clCodeNm, String clCodeDc, String useAt,
                                LocalDateTime frstRegistPnttm, String frstRegisterId,
                                LocalDateTime lastUpdtPnttm, String lastUpdusrId) {
}
