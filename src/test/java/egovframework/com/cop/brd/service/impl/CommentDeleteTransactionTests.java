package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.entity.Comment;
import egovframework.com.cop.brd.entity.CommentId;
import egovframework.com.cop.brd.repository.EgovCommentRepository;
import egovframework.com.cop.brd.service.CommentVO;
import egovframework.com.cop.brd.service.EgovCommentService;
import egovframework.com.cop.brd.util.EgovBoardUtility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class CommentDeleteTransactionTests {

    @Autowired
    EgovCommentService service;

    @Autowired
    EgovCommentRepository repository;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void deleteDeactivatesCommentWithTransaction() {
        seedArticle();
        insertComment(1, "BBSMSTR_000000000001DEFAULTBBS", 91842L, 1L);

        CommentVO vo = new CommentVO();
        vo.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        vo.setNttId(91842L);
        vo.setAnswerNo(1L);

        service.deleteArticleComment(vo, Map.of("uniqId", "TEST1"));

        Comment comment = repository.findById(new CommentId() {{
            setBbsId("BBSMSTR_000000000001DEFAULTBBS");
            setNttId(91842L);
            setAnswerNo(1L);
        }}).orElseThrow();
        assertThat(comment.getUseAt()).isEqualTo("N");
        assertThat(comment.getLastUpdusrId()).isEqualTo("TEST1");
    }

    private void seedArticle() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                Long.class, "BBSMSTR_000000000001DEFAULTBBS", 91842L);
        if (count != null && count > 0) {
            return;
        }
        jdbc.update("""
                INSERT INTO COMTNBBS (NTT_ID, BBS_ID, NTT_NO, NTT_SJ, NTT_CN, ANSWER_AT, PARNTSCTT_NO,
                                      ANSWER_LC, SORT_ORDR, RDCNT, USE_AT, NTCE_BGNDE, NTCE_ENDDE, NTCR_ID,
                                      NTCR_NM, PASSWORD, ATCH_FILE_ID, NOTICE_AT, SJ_BOLD_AT, SECRET_AT,
                                      FRST_REGIST_PNTTM, FRST_REGISTER_ID)
                VALUES (?, ?, 0, '댓글 테스트', '내용', 'N', 0, 0, 0, 0, 'Y', '', '', ?, ?, '', '', 'N', 'N', 'N',
                        CURRENT_TIMESTAMP, ?)
                """, 91842L, "BBSMSTR_000000000001DEFAULTBBS", "USRCNFRM_99999999999", "웹마스터", "USRCNFRM_99999999999");
    }

    private void insertComment(int number, String bbsId, long nttId, long answerNo) {
        jdbc.update("""
                INSERT INTO COMTNCOMMENT (BBS_ID, NTT_ID, ANSWER_NO, WRTER_ID, WRTER_NM, ANSWER,
                                          USE_AT, FRST_REGIST_PNTTM, FRST_REGISTER_ID)
                VALUES (?, ?, ?, ?, ?, ?, 'Y', CURRENT_TIMESTAMP, ?)
                """, bbsId, nttId, answerNo, "TEST1", "테스트1", "댓글", "TEST1");
    }
}
