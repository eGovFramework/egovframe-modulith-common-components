package egovframework.com.uss.olp.qmc.api;

/**
 * 설문지 조회 결과. 일자는 화면 표시 형식(설문기간 yyyy/MM/dd, 등록·수정일 yyyy-MM-dd)으로 담는다.
 */
public record QestnrInfoSummary(String qustnrTmplatId, String qestnrId, String qustnrSj, String qustnrPurps,
                                String qustnrWritingGuidanceCn, String qustnrTrget, String qustnrTrgetNm,
                                String qustnrBgnde, String qustnrEndde, String frstRegistPnttm,
                                String frstRegisterId, String lastUpdtPnttm, String lastUpdusrId,
                                String userNm, String qustnrTmplatTy) {
}
