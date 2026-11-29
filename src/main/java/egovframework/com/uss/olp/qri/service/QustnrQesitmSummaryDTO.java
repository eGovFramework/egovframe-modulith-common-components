package egovframework.com.uss.olp.qri.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * 설문문항 (설문관리·설문문항 화면의 통계 팝업용, 설문제목·유형명·등록자명 포함)
 */
@Getter
@Setter
@AllArgsConstructor
public class QustnrQesitmSummaryDTO {

    private String qustnrTmplatId;
    private String qestnrId;
    private String qustnrQesitmId;
    private String qustnrSj;
    private String qestnSn;
    private String qestnTyCode;
    private String qestnTyNm;
    private String qestnCn;
    private String mxmmChoiseCo;
    private String frstRegistPnttm;
    private String frstRegisterId;
    private String lastUpdtPnttm;
    private String lastUpdusrId;
    private String userNm;

}
