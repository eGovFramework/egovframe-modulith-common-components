package egovframework.com.cmm.security;

import egovframework.com.cmm.security.ownership.EgovOwnershipCheckController;
import egovframework.com.cmm.security.ownership.OwnershipAuthorizationManager.OwnershipDecision;
import egovframework.com.uss.olp.qmc.service.QestnrInfoVO;
import egovframework.com.uss.olp.qmc.web.EgovQestnrInfoController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 소유권 확인 Pointcut(@OwnerCheck)과 화면용 확인 API 를 검증한다.
 * 내장 HSQLDB 기본값 설문지(QMANAGE_000000000001)는 webmaster 가 등록했으며 TEST1 은 등록자가 아닌 관리자이다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class OwnershipCheckTests {

    private static final String QESTNR_ID = "QMANAGE_000000000001";

    @Autowired
    EgovQestnrInfoController qestnrInfoController;

    @Autowired
    EgovOwnershipCheckController ownershipCheckController;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private static QestnrInfoVO qestnrInfoVO() {
        QestnrInfoVO vo = new QestnrInfoVO();
        vo.setQustnrTmplatId("QTMPLA_0000000000001");
        vo.setQestnrId(QESTNR_ID);
        return vo;
    }

    private static void login(String userId) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void ownerCanOpenUpdateView() {
        login("webmaster");
        assertThat(qestnrInfoController.qestnrInfoUpdateView(qestnrInfoVO(), new ExtendedModelMap()))
                .isEqualTo("uss/olp/qmc/qestnrInfoUpdate");
    }

    @Test
    void nonOwnerIsDeniedBeforeUpdateViewAndDelete() {
        login("TEST1");
        assertThatThrownBy(() -> qestnrInfoController.qestnrInfoUpdateView(qestnrInfoVO(), new ExtendedModelMap()))
                .isInstanceOf(AuthorizationDeniedException.class)
                .satisfies(e -> assertThat(((AuthorizationDeniedException) e).getAuthorizationResult())
                        .isInstanceOf(OwnershipDecision.class));
        assertThatThrownBy(() -> qestnrInfoController.qestnrInfoDelete(qestnrInfoVO(), new MockHttpServletRequest()))
                .isInstanceOf(AuthorizationDeniedException.class);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTNQESTNRINFO WHERE QESTNR_ID = ?", Integer.class, QESTNR_ID)).isEqualTo(1);
    }

    @Test
    void ownershipCheckApiReportsOwnerAndMessage() {
        login("webmaster");
        assertThat(body(Map.of("resource", "qestnrInfo", "qestnrId", QESTNR_ID))).containsEntry("owner", true);

        login("TEST1");
        assertThat(body(Map.of("resource", "qestnrInfo", "qestnrId", QESTNR_ID)))
                .containsEntry("owner", false)
                .containsKey("message");
    }

    @Test
    void missingTargetIsNotOwned() {
        login("webmaster");
        assertThat(body(Map.of("resource", "qestnrInfo", "qestnrId", "QMANAGE_999999999999"))).containsEntry("owner", false);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> body(Map<String, Object> request) {
        return (Map<String, Object>) ownershipCheckController.ownershipCheck(request).getBody();
    }

}
