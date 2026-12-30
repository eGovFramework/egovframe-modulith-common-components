package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.service.CommentVO;
import egovframework.com.cop.brd.service.EgovCommentService;
import egovframework.com.cop.brd.service.EgovBoardService;
import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.entity.Comment;
import egovframework.com.cop.brd.repository.EgovCommentRepository;
import org.springframework.data.domain.PageRequest;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 댓글 등록 본문 길이 검증.
 * 본문이 200자를 넘으면 등록 전에 FdlException 이 발생하고
 * 열 너비(200자) 경계와 공백만 있는 본문도 거부된다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = "opensearch.synclog.enabled=true")
@Transactional
class CommentContentLengthTests {

    private static final Map<String, String> WEBMASTER = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovCommentService commentService;

    @Autowired
    EgovBoardService boardService;

    @Autowired
    EgovCommentRepository commentRepository;

    @Autowired
    JdbcTemplate jdbc;

    private String bbsId;

    @BeforeEach
    void createBoard() {
        jdbc.update("DELETE FROM COMTNBBSMASTER WHERE BBS_ID = 'BBSMSTR_000000000097'");
        jdbc.update("INSERT INTO COMTNBBSMASTER (BBS_ID, BBS_NM, BBS_TY_CODE, FILE_ATCH_POSBL_AT, "
                + "ATCH_POSBL_FILE_NUMBER, USE_AT, FRST_REGISTER_ID, FRST_REGIST_PNTTM) "
                + "VALUES ('BBSMSTR_000000000097', '댓글 길이 테스트 게시판', 'BBST01', 'N', 0, 'Y', "
                + "'USRCNFRM_99999999999', CURRENT_TIMESTAMP)");
        bbsId = "BBSMSTR_000000000097";
    }

    @Test
    void overlongContentIsRejectedBeforeSaving() throws Exception {
        BbsVO article = boardService.insert(newArticle(bbsId), List.of(), WEBMASTER);

        CommentVO tooLong = new CommentVO();
        tooLong.setBbsId(bbsId);
        tooLong.setNttId(article.getNttId());
        tooLong.setAnswer("가".repeat(201));

        assertThatThrownBy(() -> commentService.insertArticleComment(tooLong, WEBMASTER))
                .isInstanceOf(FdlException.class);

        assertThat(commentRepository.findAllByCommentId_BbsIdAndCommentId_NttIdAndUseAt(
                bbsId, article.getNttId(), "Y", org.springframework.data.domain.PageRequest.of(0, 10)))
                .isEmpty();
    }

    @Test
    void boundaryLengthContentIsAccepted() throws Exception {
        BbsVO article = boardService.insert(newArticle(bbsId), List.of(), WEBMASTER);

        CommentVO boundary = new CommentVO();
        boundary.setBbsId(bbsId);
        boundary.setNttId(article.getNttId());
        boundary.setAnswer("나".repeat(200));

        commentService.insertArticleComment(boundary, WEBMASTER);

        // JDBC 는 커밋 전 쓰기 변경을 보지 못하므로 같은 트랜잭션의 리포지토리로 확인한다.
        List<Comment> saved = commentRepository
                .findAllByCommentId_BbsIdAndCommentId_NttIdAndUseAt(bbsId, article.getNttId(), "Y", PageRequest.of(0, 10))
                .getContent();
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).getAnswer()).isEqualTo("나".repeat(200));
    }

    @Test
    void blankContentIsRejected() throws Exception {
        BbsVO article = boardService.insert(newArticle(bbsId), List.of(), WEBMASTER);

        CommentVO blank = new CommentVO();
        blank.setBbsId(bbsId);
        blank.setNttId(article.getNttId());
        blank.setAnswer("   ");

        assertThatThrownBy(() -> commentService.insertArticleComment(blank, WEBMASTER))
                .isInstanceOf(FdlException.class);
    }

    private BbsVO newArticle(String bbsId) {
        BbsVO vo = new BbsVO();
        vo.setBbsId(bbsId);
        vo.setNttSj("댓글 길이 테스트 게시글");
        vo.setNttCn("<p>본문</p>");
        return vo;
    }
}
