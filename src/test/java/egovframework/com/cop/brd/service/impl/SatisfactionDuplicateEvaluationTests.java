package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.service.EgovStsfdgService;
import egovframework.com.cop.brd.service.StsfdgVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class SatisfactionDuplicateEvaluationTests {

    @Autowired
    EgovStsfdgService service;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void sameUserCannotEvaluateSameArticleTwice() throws Exception {
        seedArticle(91842L, "BBSMSTR_000000000001DEFAULTBBS");

        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("uniqId", "USRCNFRM_00000000000");
        userInfo.put("userName", "테스트1");

        StsfdgVO first = new StsfdgVO();
        first.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        first.setNttId(91842L);
        first.setStsfdgNo("");
        first.setStsfdg(5);
        first.setStsfdgCn("첫 번째 평가");

        StsfdgVO second = new StsfdgVO();
        second.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        second.setNttId(91842L);
        second.setStsfdgNo("");
        second.setStsfdg(4);
        second.setStsfdgCn("두 번째 평가");

        assertThat(service.insertStsfdg(first, userInfo)).isEqualTo(0);
        // 동일 사용자·동일 게시글 재평가 시 기존 평가를 갱신하고 새 값을 반환하지 않아야 함
        assertThat(service.insertStsfdg(second, userInfo)).isEqualTo(-1);

        // 기존 평가는 유지되고 새 평가는 등록되지 않아야 함
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM COMTNSTSFDG WHERE BBS_ID = ? AND NTT_ID = ? AND WRTER_ID = ? AND USE_AT = 'Y'",
                Integer.class, "BBSMSTR_000000000001DEFAULTBBS", 91842L, "USRCNFRM_00000000000");
        assertThat(count).isEqualTo(1);
    }

    private void seedArticle(long nttId, String bbsId) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                Long.class, bbsId, nttId);
        if (count != null && count > 0) {
            return;
        }
        jdbc.update("""
                INSERT INTO COMTNBBS (NTT_ID, BBS_ID, NTT_NO, NTT_SJ, NTT_CN, ANSWER_AT, PARNTSCTT_NO,
                                      ANSWER_LC, SORT_ORDR, RDCNT, USE_AT, NTCE_BGNDE, NTCE_ENDDE, NTCR_ID,
                                      NTCR_NM, PASSWORD, ATCH_FILE_ID, NOTICE_AT, SJ_BOLD_AT, SECRET_AT,
                                      FRST_REGIST_PNTTM, FRST_REGISTER_ID)
                VALUES (?, ?, 0, ?, ?, 'N', 0, 0, 0, 0, 'Y', NULL, NULL, ?, ?, '', '', NULL, 'N', 'N',
                        CURRENT_TIMESTAMP, ?)
                """, nttId, bbsId, "테스트제목", "테스트내용", "USRCNFRM_99999999999", "웹마스터", "USRCNFRM_99999999999");
    }
}
