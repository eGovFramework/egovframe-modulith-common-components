package egovframework.com.uss.olp.qqm.api;

/**
 * 설문문항 조회 결과. 등록·수정일은 yyyy-MM-dd 형식으로 담는다.
 */
public record QustnrQesitmSummary(String qustnrTmplatId, String qestnrId, String qustnrQesitmId, String qestnSn,
                                  String qestnTyCode, String qestnTyNm, String qestnCn, String mxmmChoiseCo,
                                  String frstRegistPnttm, String frstRegisterId, String lastUpdtPnttm,
                                  String lastUpdusrId, String userNm) {
}
