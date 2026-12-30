package egovframework.com.cop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 공지 수가 페이지 단위를 초과할 때의 게시판 목록 검증.
 * 기존에는 공지 수만큼 페이지 단위를 차감해 공지 >= 단위이면 단위가 0 또는
 * 음수가 돼 페이징 렌더러가 실패하거나 잘못된 페이지 수를 만들 수 있었다.
 */
@SpringBootTest(properties = "egov.page.unit=3")
@AutoConfigureMockMvc
@Transactional
class NoticePageUnitTests {

    private static final String BOARD = "BBSMSTR_000000000001DEFAULTBBS";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    egovframework.com.cop.brd.service.EgovBoardService boardService;

    MockHttpSession session;
    CsrfToken token;

    @BeforeEach
    void logInAsAdmin() throws Exception {
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO MSATNUSERINFO (ESNTL_ID, USER_ID, PASSWORD, USER_SE, USER_NM, USER_STTUS) VALUES (?, ?, ?, 'USR', ?, 'P')",
                "USRCNFRM_NOTCE000001", "noticeadmin", new BCryptPasswordEncoder().encode(password), "noticeadmin");
        jdbc.update("INSERT INTO MSATNEMPLYRSCRTYESTBS (SCRTY_DTRMN_TRGET_ID, AUTHOR_CODE) VALUES (?, 'ROLE_ADMIN')",
                "USRCNFRM_NOTCE000001");

        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken loginToken = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        MvcResult result = mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) page.getRequest().getSession())
                        .param("username", "USRnoticeadmin")
                        .param("password", password)
                        .param(loginToken.getParameterName(), loginToken.getToken()))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession();

        MvcResult view = mockMvc.perform(get("/cop/brd/board").param("bbsId", BOARD).session(session)).andReturn();
        token = (CsrfToken) view.getRequest().getAttribute(CsrfToken.class.getName());
    }

    @BeforeEach
    void seedNotices() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM COMTNBBS WHERE BBS_ID = ? AND NOTICE_AT = 'Y'",
                Long.class, BOARD);
        if (count != null && count > 0) {
            return;
        }
        // 공지 5개: 페이지 단위(3)를 초과해 차감 시 단위가 음수가 되던 시나리오.
        for (int i = 1; i <= 5; i++) {
            jdbc.update("""
                    INSERT INTO COMTNBBS (NTT_ID, BBS_ID, NTT_NO, NTT_SJ, NTT_CN, ANSWER_AT, PARNTSCTT_NO,
                                          ANSWER_LC, SORT_ORDR, RDCNT, USE_AT, NTCE_BGNDE, NTCE_ENDDE, NTCR_ID,
                                          NTCR_NM, PASSWORD, ATCH_FILE_ID, NOTICE_AT, SJ_BOLD_AT, SECRET_AT,
                                          FRST_REGIST_PNTTM, FRST_REGISTER_ID)
                    VALUES (?, ?, 0, ?, '공지 내용', 'N', 0, 0, 0, 0, 'Y', '', '', 'USRCNFRM_99999999999', '웹마스터', '', '', 'Y', 'N', 'N',
                            CURRENT_TIMESTAMP, 'USRCNFRM_99999999999')
                    """, 92000L + i, BOARD, "공지 " + i);
        }
        // 일반 글 20개: 공지 5개가 단위(3)를 초과해 차감 후에도 목록이 조회되는지 확인.
        for (int i = 1; i <= 20; i++) {
            jdbc.update("""
                    INSERT INTO COMTNBBS (NTT_ID, BBS_ID, NTT_NO, NTT_SJ, NTT_CN, ANSWER_AT, PARNTSCTT_NO,
                                          ANSWER_LC, SORT_ORDR, RDCNT, USE_AT, NTCE_BGNDE, NTCE_ENDDE, NTCR_ID,
                                          NTCR_NM, PASSWORD, ATCH_FILE_ID, NOTICE_AT, SJ_BOLD_AT, SECRET_AT,
                                          FRST_REGIST_PNTTM, FRST_REGISTER_ID)
                    VALUES (?, ?, 0, ?, '내용', 'N', 0, 0, 0, 0, 'Y', '', '', 'USRCNFRM_99999999999', '웹마스터', '', '', NULL, 'N', 'N',
                            CURRENT_TIMESTAMP, 'USRCNFRM_99999999999')
                    """, 92100L + i, BOARD, "일반 글 " + i);
        }
    }

    @Test
    void boardListSurvivesWhenNoticesExceedPageUnit() throws Exception {
        mockMvc.perform(post("/cop/brd/boardList")
                        .session(session)
                        .param("bbsId", BOARD)
                        .param("pageIndex", "1")
                        .param(token.getParameterName(), token.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noticeList").isArray())
                .andExpect(jsonPath("$.noticeList.length()").value(5))
                // 공지 5개가 단위(3)를 초과해 차감해도 목록 단위가 최소 1이 돼
                // 일반 글 20건이 20페이지로 정상 계산된다.
                // 수정 전: 단위 3-5=-2 → 페이지 수 왜곡(20건이 4페이지처럼 표시).
                .andExpect(jsonPath("$.pagination").value(org.hamcrest.Matchers.containsString("linkPage(20)")));
    }
}