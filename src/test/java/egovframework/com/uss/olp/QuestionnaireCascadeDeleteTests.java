package egovframework.com.uss.olp;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 설문 하위 데이터 연쇄 삭제가 소유 모듈의 동기 이벤트 리스너로 FK 순서대로 처리되는지 검증한다.
 * 내장 HSQLDB 기본값 데이터(설문지 1건: 문항 3, 항목 7, 응답자 5, 응답결과 19)를 사용하며 테스트마다 롤백한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class QuestionnaireCascadeDeleteTests {

    private static final String TMPLAT_ID = "QTMPLA_0000000000001";
    private static final String QESTNR_ID = "QMANAGE_000000000001";
    private static final String QESITM_ID = "QQESTN_0000000000001";
    private static final Map<String, String> OWNER = Map.of("uniqId", "USRCNFRM_99999999999");

    @Autowired
    egovframework.com.uss.olp.qtm.service.EgovQustnrTmplatService qustnrTmplatService;

    @Autowired
    egovframework.com.uss.olp.qmc.service.EgovQestnrInfoService qestnrInfoService;

    @Autowired
    egovframework.com.uss.olp.qqm.service.EgovQustnrQesitmService qustnrQesitmService;

    @Autowired
    EntityManager entityManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void deletingQesitmRemovesItsItemsAndResults() {
        var vo = new egovframework.com.uss.olp.qqm.service.QustnrQesitmVO();
        vo.setQustnrTmplatId(TMPLAT_ID);
        vo.setQestnrId(QESTNR_ID);
        vo.setQustnrQesitmId(QESITM_ID);

        assertThat(qustnrQesitmService.delete(vo, OWNER)).isTrue();
        entityManager.flush();

        assertThat(count("COMTNQUSTNRQESITM")).isEqualTo(2);
        assertThat(count("COMTNQUSTNRIEM")).isEqualTo(4);
        assertThat(count("COMTNQUSTNRRSPNSRESULT")).isEqualTo(14);
        assertThat(count("COMTNQUSTNRRESPONDINFO")).isEqualTo(5);
    }

    @Test
    void deletingQestnrInfoRemovesAllChildrenButKeepsTemplate() {
        var vo = new egovframework.com.uss.olp.qmc.service.QestnrInfoVO();
        vo.setQustnrTmplatId(TMPLAT_ID);
        vo.setQestnrId(QESTNR_ID);

        assertThat(qestnrInfoService.delete(vo, OWNER)).isTrue();
        entityManager.flush();

        assertThat(count("COMTNQESTNRINFO")).isZero();
        assertThat(count("COMTNQUSTNRQESITM")).isZero();
        assertThat(count("COMTNQUSTNRIEM")).isZero();
        assertThat(count("COMTNQUSTNRRESPONDINFO")).isZero();
        assertThat(count("COMTNQUSTNRRSPNSRESULT")).isZero();
        assertThat(count("COMTNQUSTNRTMPLAT")).isEqualTo(1);
    }

    @Test
    void deletingTemplateRemovesEverything() {
        var vo = new egovframework.com.uss.olp.qtm.service.QustnrTmplatVO();
        vo.setQustnrTmplatId(TMPLAT_ID);

        assertThat(qustnrTmplatService.delete(vo, OWNER)).isTrue();
        entityManager.flush();

        assertThat(count("COMTNQUSTNRTMPLAT")).isZero();
        assertThat(count("COMTNQESTNRINFO")).isZero();
        assertThat(count("COMTNQUSTNRQESITM")).isZero();
        assertThat(count("COMTNQUSTNRIEM")).isZero();
        assertThat(count("COMTNQUSTNRRESPONDINFO")).isZero();
        assertThat(count("COMTNQUSTNRRSPNSRESULT")).isZero();
    }

    private int count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

}
