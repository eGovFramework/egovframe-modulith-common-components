package egovframework.com.cmm.config;

import jakarta.servlet.http.HttpSession;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * egovframe-boot-starter-security 필터체인 검증 (application.yml 의 org.egovframe.security).
 * 보안 헤더, 미인증 리다이렉트, permit-all, CSRF, 폼 로그인(BCrypt), DB 롤 기반 URL 인가를 확인한다.
 * 테스트 계정은 테스트마다 생성 후 롤백한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EgovSecurityFilterChainTests {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void createTestUsers() {
        String hash = new BCryptPasswordEncoder().encode(PASSWORD);
        createUser("USRCNFRM_TEST0000001", "secadmin", hash, "ROLE_ADMIN");
        createUser("USRCNFRM_TEST0000002", "secuser", hash, "ROLE_USER");
    }

    @Test
    void responsesCarrySecurityHeaders() throws Exception {
        mockMvc.perform(get("/uat/uia/loginView"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
    }

    @Test
    void anonymousIsRedirectedToLoginForProtectedUrl() throws Exception {
        MvcResult result = mockMvc.perform(get("/sec/ram/authorInfoListView")).andReturn();
        assertThat(result.getResponse().getStatus()).isEqualTo(302);
        assertThat(result.getResponse().getRedirectedUrl()).endsWith("/uat/uia/loginView");
    }

    @Test
    void staticResourcesAndHealthArePermitted() throws Exception {
        mockMvc.perform(get("/css/egovframe.css")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void loginWithoutCsrfTokenIsRejected() throws Exception {
        // EgovAccessDeniedHandler 가 csrf-access-denied-url 로 forward (대상 화면이 403 으로 응답)
        mockMvc.perform(post("/uat/uia/actionLogin")
                        .param("username", "USRsecadmin")
                        .param("password", PASSWORD))
                .andExpect(forwardedUrl("/uat/uia/csrfAccessDenied"));
    }

    @Test
    void adminCanAccessUrlMappedToItsRole() throws Exception {
        MockHttpSession session = login("USRsecadmin");

        mockMvc.perform(get("/sec/ram/authorInfoListView").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void userIsDeniedUrlNotMappedToItsRole() throws Exception {
        MockHttpSession session = login("USRsecuser");

        // EgovAccessDeniedHandler 가 access-denied-url 로 forward (대상 화면이 403 으로 응답)
        mockMvc.perform(get("/sec/ram/authorInfoListView").session(session))
                .andExpect(forwardedUrl("/uat/uia/accessDenied"));
    }

    @Test
    void wrongPasswordFailsLogin() throws Exception {
        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());

        mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) page.getRequest().getSession())
                        .param("username", "USRsecadmin")
                        .param("password", "wrong-" + PASSWORD)
                        .param(token.getParameterName(), token.getToken()))
                .andExpect(redirectedUrl("/uat/uia/loginFailure"));
    }

    /**
     * 로그인 화면에서 CSRF 토큰을 받아 폼 로그인한다. 로그인 화면은 username 에 사용자구분(USER_SE)+아이디를 보낸다.
     */
    private MockHttpSession login(String username) throws Exception {
        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
        HttpSession session = page.getRequest().getSession();

        MvcResult result = mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) session)
                        .param("username", username)
                        .param("password", PASSWORD)
                        .param(token.getParameterName(), token.getToken()))
                .andExpect(redirectedUrl("/"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    private void createUser(String esntlId, String userId, String passwordHash, String authorCode) {
        jdbcTemplate.update("INSERT INTO MSATNUSERINFO (ESNTL_ID, USER_ID, PASSWORD, USER_SE, USER_NM, USER_STTUS) VALUES (?, ?, ?, 'USR', ?, 'P')",
                esntlId, userId, passwordHash, userId);
        jdbcTemplate.update("INSERT INTO MSATNEMPLYRSCRTYESTBS (SCRTY_DTRMN_TRGET_ID, AUTHOR_CODE) VALUES (?, ?)",
                esntlId, authorCode);
    }

}
