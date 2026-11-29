package egovframework.com.ext;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 통합검색·벡터검색 API 는 pageIndex 가 1 보다 작으면 검색하지 않고 400 으로 응답한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SearchPageIndexTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    MockHttpSession session;

    CsrfToken token;

    @BeforeEach
    void logInAsAdmin() throws Exception {
        String password = UUID.randomUUID().toString();
        jdbcTemplate.update("INSERT INTO MSATNUSERINFO (ESNTL_ID, USER_ID, PASSWORD, USER_SE, USER_NM, USER_STTUS) VALUES (?, ?, ?, 'USR', ?, 'P')",
                "USRCNFRM_SRCH0000001", "srchadmin", new BCryptPasswordEncoder().encode(password), "srchadmin");
        jdbcTemplate.update("INSERT INTO MSATNEMPLYRSCRTYESTBS (SCRTY_DTRMN_TRGET_ID, AUTHOR_CODE) VALUES (?, 'ROLE_ADMIN')",
                "USRCNFRM_SRCH0000001");

        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken loginToken = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        MvcResult result = mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) page.getRequest().getSession())
                        .param("username", "USRsrchadmin")
                        .param("password", password)
                        .param(loginToken.getParameterName(), loginToken.getToken()))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession();

        MvcResult view = mockMvc.perform(get("/ext/ops/searchPageView").session(session)).andReturn();
        token = (CsrfToken) view.getRequest().getAttribute(CsrfToken.class.getName());
    }

    @Test
    void textSearchRejectsPageIndexBelowOne() throws Exception {
        mockMvc.perform(post("/ext/ops/textSearchResult").session(session)
                        .param("pageIndex", "0")
                        .param("searchWrd", "test")
                        .param(token.getParameterName(), token.getToken()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("pageIndex must be greater than zero"));
    }

    @Test
    void vectorSearchRejectsPageIndexBelowOne() throws Exception {
        mockMvc.perform(post("/ext/ops/vectorSearchResult").session(session)
                        .param("pageIndex", "-1")
                        .param("searchWrd", "test")
                        .param(token.getParameterName(), token.getToken()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("pageIndex must be greater than zero"));
    }

}
