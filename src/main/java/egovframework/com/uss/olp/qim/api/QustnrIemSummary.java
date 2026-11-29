package egovframework.com.uss.olp.qim.api;

/**
 * 설문항목 조회 결과. 등록·수정일은 yyyy-MM-dd 형식으로 담는다.
 */
public record QustnrIemSummary(String qustnrTmplatId, String qestnrId, String qustnrQesitmId, String qustnrIemId,
                               String iemSn, String iemCn, String etcAnswerAt, String frstRegistPnttm,
                               String frstRegisterId, String lastUpdtPnttm, String lastUpdusrId, String userNm) {
}
