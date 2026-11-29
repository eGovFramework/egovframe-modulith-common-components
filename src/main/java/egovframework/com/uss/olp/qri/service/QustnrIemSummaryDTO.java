package egovframework.com.uss.olp.qri.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * 설문항목 (설문문항 화면의 통계 팝업용, 설문제목·질문내용·등록자명 포함)
 */
@Getter
@Setter
@AllArgsConstructor
public class QustnrIemSummaryDTO {

    private String qustnrTmplatId;
    private String qestnrId;
    private String qustnrSj;
    private String qustnrQesitmId;
    private String qestnCn;
    private String qustnrIemId;
    private String iemSn;
    private String iemCn;
    private String etcAnswerAt;
    private String frstRegistPnttm;
    private String frstRegisterId;
    private String lastUpdtPnttm;
    private String lastUpdusrId;
    private String userNm;

}
