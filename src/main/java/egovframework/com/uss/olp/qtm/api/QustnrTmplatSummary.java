package egovframework.com.uss.olp.qtm.api;

/**
 * 설문템플릿 조회 결과
 */
public record QustnrTmplatSummary(String qustnrTmplatId, String qustnrTmplatTy, String qustnrTmplatDc,
                                  String qustnrTmplatPathNm, String frstRegisterId, String lastUpdusrId,
                                  byte[] qustnrTmplatImageInfo) {
}
