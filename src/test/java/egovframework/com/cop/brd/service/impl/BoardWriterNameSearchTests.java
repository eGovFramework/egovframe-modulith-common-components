package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.service.EgovBoardService;
import egovframework.com.cop.brd.service.EgovFileService;
import egovframework.com.cop.brd.service.FileVO;
import egovframework.com.uat.uia.entity.UserMaster;
import egovframework.com.uat.uia.repository.EgovUserMasterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class BoardWriterNameSearchTests {

    @Autowired
    EgovBoardService service;

    @Autowired
    EgovFileService fileService;

    @Autowired
    EgovUserMasterRepository userRepository;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void searchByWriterNamePartialMatchReturnsPosts() {
        // 시드 데이터의 TEST1(테스트1) 사용자를 작성자로 하는 글
        seedArticle(91842L, "BBSMSTR_000000000001DEFAULTBBS", "테스트제목", "테스트내용", "USRCNFRM_00000000000");

        BbsVO vo = new BbsVO();
        vo.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        vo.setSearchCondition("3");
        vo.setSearchKeyword("테스트");
        vo.setPageIndex(1);
        vo.setFirstIndex(0);
        vo.setPageUnit(10);

        Map<String, Object> result = service.list(vo);

        assertThat(result).isNotNull();
        assertThat(result.get("totalElements")).isEqualTo(1L);
    }

    private void seedArticle(long nttId, String bbsId, String nttSj, String nttCn, String writerId) {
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
                """, nttId, bbsId, nttSj, nttCn, writerId, "웹마스터", writerId);
    }
}
