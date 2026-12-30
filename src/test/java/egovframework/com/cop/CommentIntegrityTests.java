package egovframework.com.cop;

import egovframework.com.cop.brd.service.CommentVO;
import egovframework.com.cop.brd.service.EgovCommentService;
import egovframework.com.cop.brd.entity.Comment;
import egovframework.com.cop.brd.entity.CommentId;
import egovframework.com.cop.brd.repository.EgovCommentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 댓글 등록의 트랜잭션·타임스탬프 검증.
 * - 등록은 채번과 저장이 한 트랜잭션이어야 한다. 기존에는 {@code @Transactional}이 없어
 *   채번이 커밋된 뒤 저장이 실패하면 고아 채번과 유령 댓글이 남을 수 있었다.
 * - 등록 시 {@code LAST_UPDT_PNTTM}이 함께 설정돼야 한다. 기존에는 NULL이 저장돼
 *   목록 정렬과 "수정된 댓글" 표시가 왜곡됐다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:commentIntegrity;shutdown=true",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql",
        "opensearch.synclog.enabled=false"
})
@DirtiesContext
class CommentIntegrityTests {

    private static final String BOARD = "BBSMSTR_000000000001DEFAULTBBS";
    private static final long ARTICLE = 91901L;
    private static final Map<String, String> USER = Map.of(
            "uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovCommentService service;

    @Autowired
    EgovCommentRepository repository;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void registersCommentWithBothTimestamps() throws Exception {
        seedArticle();

        CommentVO vo = comment("첫 댓글입니다.");
        service.insertArticleComment(vo, USER);

        Comment saved = repository.findById(id(vo.getAnswerNo())).orElseThrow();
        assertThat(saved.getAnswer()).isEqualTo("첫 댓글입니다.");
        assertThat(saved.getFrstRegistPnttm()).isNotNull();
        assertThat(saved.getLastUpdtPnttm()).isNotNull();
        assertThat(saved.getFrstRegisterId()).isEqualTo("USRCNFRM_99999999999");
        assertThat(saved.getWrterId()).isEqualTo("USRCNFRM_99999999999");
    }

    @Test
    void idGenerationFailureLeavesNoCommentBehind() throws Exception {
        seedArticle();
        // 블록 예약 다음 호출을 실패시켜 등록을 중단한다.
        Long nextId = jdbc.queryForObject(
                "SELECT NEXT_ID FROM COMTECOPSEQ WHERE TABLE_NAME = 'ANSWER_NO'", Long.class);
        jdbc.execute("ALTER TABLE COMTECOPSEQ ADD CONSTRAINT reject_answer_no_block " +
                "CHECK (TABLE_NAME <> 'ANSWER_NO' OR NEXT_ID <= " + nextId + ")");
        try {
            assertThatThrownBy(() -> service.insertArticleComment(comment("등록 실패 댓글"), USER))
                    .isInstanceOf(Exception.class);

            assertThat(repository.findAll()).isEmpty();
        } finally {
            // 제약이 다음 테스트의 채번을 막지 않도록 되돌린다.
            jdbc.execute("ALTER TABLE COMTECOPSEQ DROP CONSTRAINT reject_answer_no_block");
        }
    }

    private void seedArticle() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                Long.class, BOARD, ARTICLE);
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
                """, ARTICLE, BOARD, "USRCNFRM_99999999999", "웹마스터", "USRCNFRM_99999999999");
    }

    private CommentVO comment(String answer) {
        CommentVO vo = new CommentVO();
        vo.setBbsId(BOARD);
        vo.setNttId(ARTICLE);
        vo.setAnswer(answer);
        return vo;
    }

    private CommentId id(Long answerNo) {
        CommentId id = new CommentId();
        id.setBbsId(BOARD);
        id.setNttId(ARTICLE);
        id.setAnswerNo(answerNo);
        return id;
    }
}