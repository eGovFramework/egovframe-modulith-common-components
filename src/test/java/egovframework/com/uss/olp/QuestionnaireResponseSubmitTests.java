package egovframework.com.uss.olp;

import egovframework.com.uss.olp.qri.service.EgovQustnrRspnsResultService;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 설문 응답 제출 시 응답결과(qri)와 응답자(qrm, 동기 이벤트 리스너)가 같은 트랜잭션에 저장되는지 검증한다.
 * 내장 HSQLDB 기본값 데이터(응답자 5, 응답결과 19)를 사용하며 테스트마다 롤백한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class QuestionnaireResponseSubmitTests {

    @Autowired
    EgovQustnrRspnsResultService qustnrRspnsResultService;

    @Autowired
    EntityManager entityManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void submittingResponseRegistersRespondentAndResults() {
        QustnrRspnsResultVO vo = new QustnrRspnsResultVO();
        vo.setQustnrTmplatId("QTMPLA_0000000000001");
        vo.setQestnrId("QMANAGE_000000000001");
        vo.setRespondNm("유관순");
        vo.setSexdstnCode("F");
        vo.setOccpTyCode("1");
        vo.setQustnrItemList(new String[]{
                "1,QQESTN_0000000000001,QESITM_0000000000003",
                "2,QQESTN_0000000000003,이벤트 기반 모듈 분리"
        });

        assertThat(qustnrRspnsResultService.insert(vo, Map.of("uniqId", "USRCNFRM_00000000001"))).isTrue();
        entityManager.flush();

        assertThat(count("COMTNQUSTNRRESPONDINFO")).isEqualTo(6);
        assertThat(count("COMTNQUSTNRRSPNSRESULT")).isEqualTo(21);
        assertThat(jdbcTemplate.queryForMap(
                "SELECT QUSTNR_RESPOND_ID, SEXDSTN_CODE, OCCP_TY_CODE, FRST_REGISTER_ID FROM COMTNQUSTNRRESPONDINFO WHERE RESPOND_NM = '유관순'"))
                .containsEntry("QUSTNR_RESPOND_ID", "QRPD_000000000000006")
                .containsEntry("SEXDSTN_CODE", "F")
                .containsEntry("OCCP_TY_CODE", "1")
                .containsEntry("FRST_REGISTER_ID", "USRCNFRM_00000000001");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTNQUSTNRRSPNSRESULT WHERE RESPOND_NM = '유관순'", Integer.class)).isEqualTo(2);
    }

    private int count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

}
