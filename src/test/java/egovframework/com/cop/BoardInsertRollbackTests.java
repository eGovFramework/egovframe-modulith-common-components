package egovframework.com.cop;

import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.service.EgovBoardService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "opensearch.synclog.enabled=true")
@Transactional
class BoardInsertRollbackTests {

    @Autowired
    EgovBoardService boardService;

    @Autowired
    EntityManager entityManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void rollingBackAcrossIdBlocksRemovesPostsAndPendingLogs() throws Exception {
        int posts = countPosts();
        int logs = countLogs();
        Map<String, String> user = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

        // 블록 크기(10)를 넘어 다음 ID를 예약하기 전에 앞선 게시글과 연계 로그를 DB에 반영한다.
        for (int i = 0; i < 11; i++) {
            BbsVO post = new BbsVO();
            post.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
            post.setNttSj("롤백 검증 " + i);
            post.setNttCn("본문");
            boardService.insert(post, List.of(), user);
            entityManager.flush();
        }
        assertThat(countPosts()).isEqualTo(posts + 11);
        assertThat(countLogs()).isEqualTo(logs + 11);

        TestTransaction.end();

        assertThat(countPosts()).isEqualTo(posts);
        assertThat(countLogs()).isEqualTo(logs);
    }

    private int countPosts() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM COMTNBBS", Integer.class);
    }

    private int countLogs() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM COMTNBBSSYNCLOG", Integer.class);
    }
}
