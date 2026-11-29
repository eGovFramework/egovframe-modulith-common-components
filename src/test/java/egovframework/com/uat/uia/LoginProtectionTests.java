package egovframework.com.uat.uia;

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

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 로그인 제한 검증 : 사용자 상태(USER_STTUS), 로그인 실패 잠금, 로그인정책 접속 IP 제한.
 * 실패 횟수는 메모리에 남으므로 테스트마다 다른 아이디를 쓴다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginProtectionTests {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String HASH = new BCryptPasswordEncoder().encode(PASSWORD);

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void approvedUserLogsIn() throws Exception {
        createUser("USRCNFRM_LOCK0000001", "lockok", "P");

        assertThat(login("USRlockok", PASSWORD, "127.0.0.1").getResponse().getRedirectedUrl()).isEqualTo("/");
    }

    @Test
    void userNotApprovedCannotLogInWithCorrectPassword() throws Exception {
        createUser("USRCNFRM_LOCK0000002", "lockwait", "A");

        assertThat(login("USRlockwait", PASSWORD, "127.0.0.1").getResponse().getRedirectedUrl())
                .isEqualTo("/uat/uia/loginFailure");
    }

    @Test
    void accountIsLockedAfterFiveFailuresEvenWithCorrectPassword() throws Exception {
        createUser("USRCNFRM_LOCK0000003", "lockfive", "P");

        for (int i = 0; i < 5; i++) {
            assertThat(login("USRlockfive", "wrong", "127.0.0.1").getResponse().getRedirectedUrl())
                    .isEqualTo("/uat/uia/loginFailure");
        }
        MvcResult locked = login("USRlockfive", PASSWORD, "127.0.0.1");
        assertThat(locked.getResponse().getRedirectedUrl()).isEqualTo("/uat/uia/loginFailure");

        // 잠금 사유를 안내한다.
        String page = mockMvc.perform(get("/uat/uia/loginFailure").locale(Locale.KOREAN).session((MockHttpSession) locked.getRequest().getSession()))
                .andReturn().getResponse().getContentAsString();
        assertThat(page).contains("5회 이상");
    }

    @Test
    void failuresBelowLockCountAreClearedBySuccess() throws Exception {
        createUser("USRCNFRM_LOCK0000004", "lockreset", "P");

        for (int i = 0; i < 4; i++) {
            login("USRlockreset", "wrong", "127.0.0.1");
        }
        assertThat(login("USRlockreset", PASSWORD, "127.0.0.1").getResponse().getRedirectedUrl()).isEqualTo("/");
        for (int i = 0; i < 4; i++) {
            login("USRlockreset", "wrong", "127.0.0.1");
        }
        assertThat(login("USRlockreset", PASSWORD, "127.0.0.1").getResponse().getRedirectedUrl()).isEqualTo("/");
    }

    @Test
    void loginFromIpNotRegisteredInPolicyIsRefused() throws Exception {
        createUser("USRCNFRM_LOCK0000005", "lockip", "P");
        jdbcTemplate.update("INSERT INTO COMTNLOGINPOLICY (EMPLYR_ID, IP_INFO, DPLCT_PERM_AT, LMTT_AT) VALUES (?, ?, 'N', 'Y')",
                "lockip", "10.1.2.3");

        MvcResult refused = login("USRlockip", PASSWORD, "10.9.9.9");
        assertThat(refused.getResponse().getRedirectedUrl()).isEqualTo("/uat/uia/loginFailure");
        String page = mockMvc.perform(get("/uat/uia/loginFailure").locale(Locale.KOREAN).session((MockHttpSession) refused.getRequest().getSession()))
                .andReturn().getResponse().getContentAsString();
        assertThat(page).contains("등록된 IP가 아니");

        assertThat(login("USRlockip", PASSWORD, "10.1.2.3").getResponse().getRedirectedUrl()).isEqualTo("/");
    }

    @Test
    void policyNotInUseDoesNotRestrictIp() throws Exception {
        createUser("USRCNFRM_LOCK0000006", "lockipoff", "P");
        jdbcTemplate.update("INSERT INTO COMTNLOGINPOLICY (EMPLYR_ID, IP_INFO, DPLCT_PERM_AT, LMTT_AT) VALUES (?, ?, 'N', 'N')",
                "lockipoff", "10.1.2.3");

        assertThat(login("USRlockipoff", PASSWORD, "10.9.9.9").getResponse().getRedirectedUrl()).isEqualTo("/");
    }

    private MvcResult login(String username, String password, String remoteAddr) throws Exception {
        MvcResult page = mockMvc.perform(get("/uat/uia/loginView")).andReturn();
        CsrfToken token = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());

        return mockMvc.perform(post("/uat/uia/actionLogin")
                        .session((MockHttpSession) page.getRequest().getSession())
                        .with(request -> {
                            request.setRemoteAddr(remoteAddr);
                            return request;
                        })
                        .param("username", username)
                        .param("password", password)
                        .param(token.getParameterName(), token.getToken()))
                .andReturn();
    }

    private void createUser(String esntlId, String userId, String userSttus) {
        jdbcTemplate.update("INSERT INTO MSATNUSERINFO (ESNTL_ID, USER_ID, PASSWORD, USER_SE, USER_NM, USER_STTUS) VALUES (?, ?, ?, 'USR', ?, ?)",
                esntlId, userId, HASH, userId, userSttus);
        jdbcTemplate.update("INSERT INTO MSATNEMPLYRSCRTYESTBS (SCRTY_DTRMN_TRGET_ID, AUTHOR_CODE) VALUES (?, 'ROLE_USER')", esntlId);
    }

}
