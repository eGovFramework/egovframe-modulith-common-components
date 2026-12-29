package egovframework.com.cop;

import egovframework.com.cop.brd.service.EgovStsfdgService;
import egovframework.com.cop.brd.service.StsfdgVO;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:boardSatisfaction;shutdown=true",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql",
        "opensearch.synclog.enabled=false"
})
@DirtiesContext
@Transactional
class BoardSatisfactionTests {

    private static final String BOARD = "BBSMSTR_000000000001DEFAULTBBS";
    private static final long ARTICLE = 91842L;

    @Autowired
    EgovStsfdgService service;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    EntityManager entityManager;

    @Test
    void averagesAllActiveRatingsForTheArticleWithoutLoadingOtherPages() {
        rating(1, BOARD, ARTICLE, 0, "Y");
        rating(2, BOARD, ARTICLE, 4, "Y");
        rating(3, BOARD, ARTICLE, 4, "Y");
        rating(4, BOARD, ARTICLE, 5, "Y");
        rating(5, BOARD, ARTICLE, 1, "N");
        rating(6, BOARD, ARTICLE + 1, 1, "Y");
        rating(7, "BBSMSTR_000000000002DEFAULTBBS", ARTICLE, 1, "Y");

        var result = list(1);
        var page = (Page<?>) result.get("sList");
        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getNumberOfElements()).isOne();
        assertThat(result.get("stsfdgAverage")).isEqualTo(3.3);
        // 평균을 구하기 위해 첫 페이지의 평가까지 엔티티로 읽지 않는다.
        assertThat(entityManager.unwrap(Session.class).getStatistics().getEntityCount()).isOne();

        assertThat(list(0).get("stsfdgAverage")).isEqualTo(3.3);
        assertThat(list(2).get("stsfdgAverage")).isEqualTo(3.3);
    }

    @Test
    void deletingTheLastRatingClearsTheCountAndAverage() {
        String ratingId = rating(1, BOARD, ARTICLE, 5, "Y");
        assertThat(list(0).get("stsfdgAverage")).isEqualTo(5.0);

        service.deleteStsfdg(ratingId, Map.of("uniqId", "author"));

        var result = list(0);
        assertThat(((Page<?>) result.get("sList")).getTotalElements()).isZero();
        assertThat(result.get("stsfdgAverage")).isEqualTo(0.0);
    }

    private Map<String, Object> list(int page) {
        StsfdgVO request = new StsfdgVO();
        request.setBbsId(BOARD);
        request.setNttId(ARTICLE);
        request.setFirstIndex(page);
        request.setRecordCountPerPage(3);
        return service.selectStsfdgList(request);
    }

    private String rating(int number, String board, long article, int score, String active) {
        int id = 990000 + number;
        jdbc.update("""
                INSERT INTO COMTNSTSFDG (STSFDG_NO, BBS_ID, NTT_ID, STSFDG, USE_AT, FRST_REGISTER_ID, FRST_REGIST_PNTTM)
                VALUES (?, ?, ?, ?, ?, 'author', ?)
                """, id, board, article, score, active, LocalDateTime.of(2026, 1, 1, 0, number));
        return String.valueOf(id);
    }
}
