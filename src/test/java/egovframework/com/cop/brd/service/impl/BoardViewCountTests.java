package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.service.BoardDTO;
import egovframework.com.cop.brd.service.EgovBoardService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 게시글 조회수 증가 검증.
 * detail 호출마다 조회수가 1씩 증가하며, 증가된 값이 응답에 반영된다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = "opensearch.synclog.enabled=true")
@Transactional
class BoardViewCountTests {

    private static final Map<String, String> WEBMASTER = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovBoardService boardService;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    EntityManager entityManager;

    @Test
    void detailIncreasesViewCountByOneEachCall() throws Exception {
        String bbsId = createBoard();
        BbsVO article = boardService.insert(newArticle(bbsId), List.of(), WEBMASTER);
        assertThat(article).isNotNull();
        entityManager.flush();

        BbsVO first = new BbsVO();
        first.setBbsId(bbsId);
        first.setNttId(article.getNttId());

        BoardDTO detail = boardService.detail(first, WEBMASTER);
        assertThat(detail.getRdcnt()).isEqualTo(1);

        BbsVO second = new BbsVO();
        second.setBbsId(bbsId);
        second.setNttId(article.getNttId());

        BoardDTO again = boardService.detail(second, WEBMASTER);
        assertThat(again.getRdcnt()).isEqualTo(2);

        Integer count = jdbc.queryForObject(
                "SELECT RDCNT FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ?",
                Integer.class, bbsId, article.getNttId());
        assertThat(count).isEqualTo(2);
    }

    private String createBoard() {
        jdbc.update("INSERT INTO COMTNBBSMASTER (BBS_ID, BBS_NM, BBS_TY_CODE, FILE_ATCH_POSBL_AT, "
                + "ATCH_POSBL_FILE_NUMBER, USE_AT, FRST_REGISTER_ID, FRST_REGIST_PNTTM) "
                + "VALUES ('BBSMSTR_000000000098', '조회수 테스트 게시판', 'BBST01', 'N', 0, 'Y', "
                + "'USRCNFRM_99999999999', CURRENT_TIMESTAMP)");
        return "BBSMSTR_000000000098";
    }

    private BbsVO newArticle(String bbsId) {
        BbsVO vo = new BbsVO();
        vo.setBbsId(bbsId);
        vo.setNttSj("조회수 테스트 게시글");
        vo.setNttCn("<p>본문</p>");
        return vo;
    }
}
