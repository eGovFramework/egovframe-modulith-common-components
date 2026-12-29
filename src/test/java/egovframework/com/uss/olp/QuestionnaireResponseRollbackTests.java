package egovframework.com.uss.olp;

import egovframework.com.uss.olp.qri.service.EgovQustnrRspnsResultService;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:surveyRollback;shutdown=true",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql"
})
@DirtiesContext
class QuestionnaireResponseRollbackTests {

    @Autowired
    EgovQustnrRspnsResultService service;

    @Autowired
    @Qualifier("qustnrRespondInfoIdGnrService")
    EgovIdGnrService resultIds;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void resultIdFailureRollsBackRespondentAndEarlierAnswers() throws Exception {
        // 10개짜리 블록에서 첫 답변에 쓸 ID 하나만 남기고 다음 블록 예약을 막는다.
        for (int i = 0; i < 9; i++) {
            resultIds.getNextStringId();
        }
        long nextId = jdbcTemplate.queryForObject(
                "SELECT NEXT_ID FROM COMTECOPSEQ WHERE TABLE_NAME = 'QESRSPNS_ID'", Long.class);
        jdbcTemplate.execute("ALTER TABLE COMTECOPSEQ ADD CONSTRAINT reject_result_block " +
                "CHECK (TABLE_NAME <> 'QESRSPNS_ID' OR NEXT_ID <= " + nextId + ")");

        QustnrRspnsResultVO vo = new QustnrRspnsResultVO();
        vo.setQustnrTmplatId("QTMPLA_0000000000001");
        vo.setQestnrId("QMANAGE_000000000001");
        vo.setRespondNm("응답실패");
        vo.setSexdstnCode("F");
        vo.setOccpTyCode("1");
        vo.setQustnrItemList(new String[]{
                "1,QQESTN_0000000000001,QESITM_0000000000003",
                "2,QQESTN_0000000000003,의견"
        });

        Map<String, String> user = Map.of("uniqId", "USRCNFRM_00000000001");
        // 테스트 트랜잭션으로 감싸지 않고 서비스 트랜잭션이 끝난 뒤 확인한다.
        assertThat(service.insert(vo, user)).isFalse();
        assertSubmission(vo.getRespondNm(), 0, 0);

        jdbcTemplate.execute("ALTER TABLE COMTECOPSEQ DROP CONSTRAINT reject_result_block");
        assertThat(service.insert(vo, user)).isTrue();
        assertSubmission(vo.getRespondNm(), 1, 2);
    }

    private void assertSubmission(String name, int expectedRespondents, int expectedAnswers) {
        int respondents = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTNQUSTNRRESPONDINFO WHERE RESPOND_NM = ?", Integer.class, name);
        int answers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTNQUSTNRRSPNSRESULT WHERE RESPOND_NM = ?", Integer.class, name);
        assertThat(respondents).isEqualTo(expectedRespondents);
        assertThat(answers).isEqualTo(expectedAnswers);
    }
}
