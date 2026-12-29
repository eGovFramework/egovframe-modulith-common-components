package egovframework.com.cmm.config;

import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// 외부 DB 설정 경로를 별도 메모리 DB로 검증한다. 업무 풀이 한 개여도 채번이 가능해야 한다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:idReservation",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "datasource.hikari.maximum-pool-size=1", "datasource.hikari.minimum-idle=1",
        "datasource.hikari.connection-timeout=2000",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql"
})
@Transactional
class IdGenerationTransactionTests {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    List<EgovIdGnrService> generators;

    private Map<String, Long> before;

    @BeforeTransaction
    void readInitialSequences() {
        // 업무 트랜잭션에서 채번 테이블의 읽기 잠금을 잡지 않는다.
        before = nextIds();
    }

    @Test
    void allocatingIdBlocksDoesNotCommitBusinessData() throws Exception {
        jdbcTemplate.update("INSERT INTO COMTCCMMNCLCODE (CL_CODE, CL_CODE_NM) VALUES ('TXM', '채번 검증')");

        // 캐시를 쓰는 경우에도 새 블록(10건)을 한 번 이상 예약한다.
        for (EgovIdGnrService generator : generators) {
            long previous = generator.getNextLongId();
            for (int i = 0; i < 10; i++) {
                long next = generator.getNextLongId();
                assertThat(next).isGreaterThan(previous);
                previous = next;
            }
        }
        TestTransaction.end();

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM COMTCCMMNCLCODE WHERE CL_CODE = 'TXM'", Integer.class)).isZero();
        Map<String, Long> after = nextIds();
        assertThat(before).isNotEmpty();
        before.forEach((key, first) -> assertThat(after.get(key)).as(key).isGreaterThanOrEqualTo(first + 11));
    }

    private Map<String, Long> nextIds() {
        Map<String, Long> ids = new HashMap<>();
        jdbcTemplate.query("SELECT TABLE_NAME, NEXT_ID FROM COMTECOPSEQ", rs -> {
            ids.put(rs.getString(1), rs.getLong(2));
        });
        return ids;
    }
}
