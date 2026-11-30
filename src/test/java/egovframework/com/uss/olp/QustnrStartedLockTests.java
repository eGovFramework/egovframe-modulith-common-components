package egovframework.com.uss.olp;

import egovframework.com.cmm.security.ownership.EgovOwnershipCheckController;
import egovframework.com.cmm.security.ownership.OwnershipAuthorizationManager.OwnershipDecision;
import egovframework.com.uss.olp.qim.service.QustnrIemVO;
import egovframework.com.uss.olp.qim.web.EgovQustnrItemController;
import egovframework.com.uss.olp.qqm.service.QustnrQesitmVO;
import egovframework.com.uss.olp.qqm.web.EgovQustnrQesitmController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 시작된 설문(시작일 이후)에는 문항·항목을 등록할 수 없고, 기존 문항·항목은 등록자도 수정·삭제할 수 없다.
 * 기본 설문지(2026-05-01 ~ 2026-05-31)와 그 문항·항목은 webmaster 가 등록했다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class QustnrStartedLockTests {

    private static final String TMPLAT_ID = "QTMPLA_0000000000001";
    private static final String QESTNR_ID = "QMANAGE_000000000001";
    private static final String QESITM_ID = "QQESTN_0000000000001";
    private static final String IEM_ID = "QESITM_0000000000001";

    @Autowired
    EgovQustnrQesitmController qesitmController;

    @Autowired
    EgovQustnrItemController itemController;

    @Autowired
    EgovOwnershipCheckController ownershipCheckController;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @SuppressWarnings("unchecked")
    private static Map<String, Object> responseBody(org.springframework.http.ResponseEntity<?> response) {
        return (Map<String, Object>) response.getBody();
    }

    private static QustnrQesitmVO qesitmVO() {
        QustnrQesitmVO vo = new QustnrQesitmVO();
        vo.setQustnrQesitmId(QESITM_ID);
        return vo;
    }

    private static QustnrIemVO iemVO() {
        QustnrIemVO vo = new QustnrIemVO();
        vo.setQustnrIemId(IEM_ID);
        return vo;
    }

    private static void login(String userId) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    /**
     * 메시지 단언이 실행 환경(JVM 기본 로케일)에 따라 달라지지 않도록 한국어로 고정한다.
     */
    @BeforeEach
    void useKoreanLocale() {
        LocaleContextHolder.setLocale(Locale.KOREAN);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void startedSurveyLocksQesitmAndIemForOwner() {
        login("webmaster");

        assertThat(body(Map.of("resource", "qustnrQesitm", "qustnrQesitmId", QESITM_ID)))
                .containsEntry("owner", false)
                .containsEntry("message", "시작된 설문에는 문항·항목을 등록·수정·삭제할 수 없습니다.");
        assertThat(body(Map.of("resource", "qustnrIem", "qustnrIemId", IEM_ID)))
                .containsEntry("owner", false);

        assertThatThrownBy(() -> qesitmController.qustnrQesitmUpdateView(qesitmVO(), new ExtendedModelMap()))
                .isInstanceOf(AuthorizationDeniedException.class)
                .satisfies(e -> assertThat(((OwnershipDecision) ((AuthorizationDeniedException) e).getAuthorizationResult())
                        .getMessageCode()).isEqualTo("fail.qustnrStarted.msg"));
        assertThatThrownBy(() -> itemController.qustnrItemDelete(iemVO(), new MockHttpServletRequest()))
                .isInstanceOf(AuthorizationDeniedException.class);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTNQUSTNRIEM WHERE QUSTNR_IEM_ID = ?", Integer.class, IEM_ID)).isEqualTo(1);
    }

    @Test
    void notStartedSurveyCanBeEditedByOwner() {
        String tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);
        jdbcTemplate.update("UPDATE COMTNQESTNRINFO SET QUSTNR_BGNDE = ?, QUSTNR_ENDDE = ? WHERE QESTNR_ID = ?",
                tomorrow, tomorrow, QESTNR_ID);
        login("webmaster");

        assertThat(body(Map.of("resource", "qustnrQesitm", "qustnrQesitmId", QESITM_ID))).containsEntry("owner", true);
        assertThat(body(Map.of("resource", "qustnrIem", "qustnrIemId", IEM_ID))).containsEntry("owner", true);
    }

    @Test
    void startedSurveyRejectsNewQesitmAndIem() {
        login("webmaster");
        QustnrQesitmVO qesitm = qesitmVO();
        qesitm.setQustnrTmplatId(TMPLAT_ID);
        qesitm.setQestnrId(QESTNR_ID);
        qesitm.setQustnrQesitmId(null);
        qesitm.setQestnCn("새 문항");
        QustnrIemVO iem = iemVO();
        iem.setQustnrTmplatId(TMPLAT_ID);
        iem.setQestnrId(QESTNR_ID);
        iem.setQustnrQesitmId(QESITM_ID);
        iem.setQustnrIemId(null);
        iem.setIemCn("새 항목");
        int qesitmCount = count("COMTNQUSTNRQESITM");
        int iemCount = count("COMTNQUSTNRIEM");

        assertThat(responseBody(qesitmController.qustnrQesitmInsert(qesitm,
                new BeanPropertyBindingResult(qesitm, "qustnrQesitmVO"), new MockHttpServletRequest())))
                .containsEntry("status", "started");
        assertThat(responseBody(itemController.qustnrItemInsert(iem,
                new BeanPropertyBindingResult(iem, "qustnrIemVO"), new MockHttpServletRequest())))
                .containsEntry("status", "started");
        assertThat(count("COMTNQUSTNRQESITM")).isEqualTo(qesitmCount);
        assertThat(count("COMTNQUSTNRIEM")).isEqualTo(iemCount);

        assertThat(responseBody(qesitmController.qestnrStartedCheck(qesitm))).containsEntry("started", true);
        assertThat(responseBody(itemController.qestnrStartedCheck(iem))).containsEntry("started", true);
    }

    @Test
    void notStartedSurveyCanBeSelectedForInsert() {
        String tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);
        jdbcTemplate.update("UPDATE COMTNQESTNRINFO SET QUSTNR_BGNDE = ? WHERE QESTNR_ID = ?", tomorrow, QESTNR_ID);
        QustnrQesitmVO qesitm = qesitmVO();
        qesitm.setQustnrTmplatId(TMPLAT_ID);
        qesitm.setQestnrId(QESTNR_ID);

        assertThat(responseBody(qesitmController.qestnrStartedCheck(qesitm))).containsEntry("started", false);
    }

    @Test
    void nonOwnerStillGetsOwnershipMessage() {
        login("TEST1");
        assertThat(body(Map.of("resource", "qustnrQesitm", "qustnrQesitmId", QESITM_ID)))
                .containsEntry("owner", false)
                .containsEntry("message", "등록자만 수정·삭제할 수 있습니다.");
    }

    private int count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> body(Map<String, Object> request) {
        return (Map<String, Object>) ownershipCheckController.ownershipCheck(request).getBody();
    }

}
