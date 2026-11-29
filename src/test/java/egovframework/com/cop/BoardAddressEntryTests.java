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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 상세 화면에 표시하는 게시판·블로그·커뮤니티 주소(GET)로 바로 들어오는 경우를 검증한다.
 * 사용 중인 대상은 목록 화면을 표시하고, 없거나 사용하지 않는 대상은 관리 목록으로 보낸다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BoardAddressEntryTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    MockHttpSession session;

    @BeforeEach
    void logInAsAdmin() throws Exception {
        String password = UUID.randomUUID().toString();
        jdbcTemplate.update("INSERT INTO MSATNUSERINFO (ESNTL_ID, USER_ID, PASSWORD, USER_SE, USER_NM, USER_STTUS) VALUES (?, ?, ?, 'USR', ?, 'P')",
                "USRCNFRM_ADDR0000001", "addradmin", new BCryptPasswordEncoder().encode(password), "addradmin");
        jdbcTemplate.update("INSERT INTO MSATNEMPLYRSCRTYESTBS (SCRTY_DTRMN_TRGET_ID, AUTHOR_CODE) VALUES (?, 'ROLE_ADMIN')",
                "USRCNFRM_ADDR0000001");

        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        MvcResult result = mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) page.getRequest().getSession())
                        .param("username", "USRaddradmin")
                        .param("password", password)
                        .param(token.getParameterName(), token.getToken()))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    void boardAddressShowsArticleList() throws Exception {
        String bbsId = jdbcTemplate.queryForObject(
                "SELECT MIN(BBS_ID) FROM COMTNBBSMASTER WHERE USE_AT = 'Y'", String.class);

        mockMvc.perform(get("/cop/brd/board").param("bbsId", bbsId).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cop/brd/boardList"));
    }

    @Test
    void boardAddressOfBlogBoardCarriesBlogName() throws Exception {
        String bbsId = jdbcTemplate.queryForObject(
                "SELECT MIN(BBS_ID) FROM COMTNBBSMASTER WHERE USE_AT = 'Y' AND BLOG_ID IS NOT NULL AND TRIM(BLOG_ID) <> ''", String.class);
        String blogNm = jdbcTemplate.queryForObject(
                "SELECT TRIM(B.BLOG_NM) FROM COMTNBBSMASTER M JOIN COMTNBLOG B ON B.BLOG_ID = M.BLOG_ID WHERE M.BBS_ID = ?", String.class, bbsId);

        mockMvc.perform(get("/cop/brd/board").param("bbsId", bbsId).session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("bbsVO", org.hamcrest.Matchers.hasProperty("blogNm", org.hamcrest.Matchers.is(blogNm))));
    }

    @Test
    void unknownOrUnusedBoardAddressRedirectsToBoardManagement() throws Exception {
        mockMvc.perform(get("/cop/brd/board").param("bbsId", "NO_SUCH_BOARD").session(session))
                .andExpect(redirectedUrl("/cop/bbs/bbsMasterListView"));

        String bbsId = jdbcTemplate.queryForObject(
                "SELECT MIN(BBS_ID) FROM COMTNBBSMASTER WHERE USE_AT = 'Y'", String.class);
        jdbcTemplate.update("UPDATE COMTNBBSMASTER SET USE_AT = 'N' WHERE BBS_ID = ?", bbsId);

        mockMvc.perform(get("/cop/brd/board").param("bbsId", bbsId).session(session))
                .andExpect(redirectedUrl("/cop/bbs/bbsMasterListView"));
    }

    @Test
    void blogAndCommunityAddressesShowBoardList() throws Exception {
        String blogId = jdbcTemplate.queryForObject("SELECT MIN(BLOG_ID) FROM COMTNBLOG WHERE USE_AT = 'Y'", String.class);
        String cmmntyId = jdbcTemplate.queryForObject("SELECT MIN(CMMNTY_ID) FROM COMTNCMMNTY WHERE USE_AT = 'Y'", String.class);

        mockMvc.perform(get("/cop/bls/blogBoardList").param("blogId", blogId).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cop/bls/bbsMasterList"));
        mockMvc.perform(get("/cop/cmy/communityBoardList").param("cmmntyId", cmmntyId).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cop/cmy/bbsMasterList"));

        mockMvc.perform(get("/cop/bls/blogBoardList").param("blogId", "NO_SUCH_BLOG").session(session))
                .andExpect(redirectedUrl("/cop/bls/blogListView"));
        mockMvc.perform(get("/cop/cmy/communityBoardList").param("cmmntyId", "NO_SUCH_CMMNTY").session(session))
                .andExpect(redirectedUrl("/cop/cmy/communityListView"));
    }

}
