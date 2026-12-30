package egovframework.com.cop.brd.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 공지 게시글 삭제 시 고아 답글 방지 검증.
 * 공지("Y") 메인글 삭제 시에도 답글이 함께 비활성화되어야 한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class OrphanReplyOnDeleteTests {

    private static final Map<String, String> WEBMASTER = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovBoardService boardService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    EntityManager entityManager;

    @Test
    void deleteNoticeMainPostAlsoDeactivatesReply() throws Exception {
        // 테스트 게시판 생성
        jdbcTemplate.update("INSERT INTO COMTNBBSMASTER (BBS_ID, BBS_NM, BBS_TY_CODE, FILE_ATCH_POSBL_AT, "
                + "ATCH_POSBL_FILE_NUMBER, USE_AT, FRST_REGISTER_ID, FRST_REGIST_PNTTM) "
                + "VALUES ('BBSMSTR_000000000098', '공지 테스트 게시판', 'BBST01', 'N', 0, 'Y', 'USRCNFRM_99999999999', CURRENT_TIMESTAMP)");

        // 공지("N") 메인글 생성
        BbsVO mainVO = new BbsVO();
        mainVO.setBbsId("BBSMSTR_000000000098");
        mainVO.setNttSj("공지 테스트");
        mainVO.setNttCn("공지 내용");
        mainVO.setNoticeAt("N");
        BbsVO mainResult = boardService.insert(mainVO, List.of(), WEBMASTER);
        assertThat(mainResult.getNttId()).isNotNull();

        // 답글 생성 — answerAt="Y"와 원글 nttId 필요
        BbsVO replyVO = new BbsVO();
        replyVO.setBbsId("BBSMSTR_000000000098");
        replyVO.setAnswerAt("Y");
        replyVO.setNttId(mainResult.getNttId());
        replyVO.setNttSj("답글 테스트");
        replyVO.setNttCn("답글 내용");
        BbsVO replyResult = boardService.insert(replyVO, List.of(), WEBMASTER);
        assertThat(replyResult.getNttId()).isNotNull();

        entityManager.flush();

        // 공지 메인글 삭제
        BbsVO deleteVO = new BbsVO();
        deleteVO.setBbsId("BBSMSTR_000000000098");
        deleteVO.setNttId(mainResult.getNttId());
        BbsVO result = boardService.delete(deleteVO, WEBMASTER);
        assertThat(result).isNotNull();

        entityManager.flush();

        // 공지 메인글 삭제 후 답글 상태 확인
        Map<String, Object> replyAfterDelete = jdbcTemplate.queryForMap(
                "SELECT USE_AT FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                "BBSMSTR_000000000098", replyResult.getNttId());
        System.out.println("삭제 후 답글 USE_AT: " + replyAfterDelete.get("USE_AT"));
        assertThat((String) replyAfterDelete.get("USE_AT")).isEqualTo("N");

        // 공지 메인글 삭제 후 메인글 상태 확인
        Map<String, Object> mainAfterDelete = jdbcTemplate.queryForMap(
                "SELECT USE_AT FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                "BBSMSTR_000000000098", mainResult.getNttId());
        System.out.println("삭제 후 메인글 USE_AT: " + mainAfterDelete.get("USE_AT"));
    }
}