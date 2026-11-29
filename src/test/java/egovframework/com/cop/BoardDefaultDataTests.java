package egovframework.com.cop;

import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterScope;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 협업 기본값(DATABASE/{dbms}/com_DML_{dbms}.sql) 검증.
 * 게시판관리 기본게시판, 기본블로그·기본커뮤니티와 각 기본게시판이 해당 관리 화면 범위에서 조회되고,
 * ID 채번 시작값이 기본값 ID 다음 번호인지 확인한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BoardDefaultDataTests {

    private static final String BLOG_ID = "BLOG_000000000000001";
    private static final String CMMNTY_ID = "CMMNTY_0000000000001";

    @Autowired
    BbsMasterApi bbsMasterApi;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void defaultBoardsAreListedInEachScope() {
        assertThat(boardIds(BbsMasterScope.general())).containsExactly("BBSMSTR_000000000001DEFAULTBBS");
        assertThat(boardIds(BbsMasterScope.blog(BLOG_ID))).containsExactly("BBSMSTR_000000000002DEFAULTBLG");
        assertThat(boardIds(BbsMasterScope.community(CMMNTY_ID))).containsExactly("BBSMSTR_000000000003DEFAULTCMY");
        assertThat(boardIds(BbsMasterScope.all())).hasSize(3);
    }

    @Test
    void defaultBlogAndCommunityAreOwnedByWebmaster() {
        assertThat(jdbcTemplate.queryForObject(
                "SELECT BLOG_NM FROM COMTNBLOG WHERE BLOG_ID = ?", String.class, BLOG_ID)).isEqualTo("기본블로그");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT CMMNTY_NM FROM COMTNCMMNTY WHERE CMMNTY_ID = ?", String.class, CMMNTY_ID)).isEqualTo("기본커뮤니티");
        // 등록자는 기본블로그·기본커뮤니티의 관리자 회원
        assertThat(jdbcTemplate.queryForObject(
                "SELECT MNGR_AT FROM COMTNCMMNTYUSER WHERE CMMNTY_ID = ? AND EMPLYR_ID = 'USRCNFRM_99999999999'",
                String.class, CMMNTY_ID)).isEqualTo("Y");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT MNGR_AT FROM COMTNBLOGUSER WHERE BLOG_ID = ? AND EMPLYR_ID = 'USRCNFRM_99999999999'",
                String.class, BLOG_ID)).isEqualTo("Y");
    }

    @Test
    void idSequencesStartAfterDefaults() {
        assertThat(nextId("BBS_ID")).isGreaterThan(3);
        assertThat(nextId("BLOG_ID")).isGreaterThan(1);
        assertThat(nextId("CMMNTY_ID")).isGreaterThan(1);
    }

    private List<String> boardIds(BbsMasterScope scope) {
        return bbsMasterApi.list(scope, null, null, PageRequest.of(0, 10)).getContent().stream()
                .map(BbsMasterDTO::getBbsId)
                .toList();
    }

    private long nextId(String tableName) {
        return jdbcTemplate.queryForObject(
                "SELECT NEXT_ID FROM COMTECOPSEQ WHERE TABLE_NAME = ?", Long.class, tableName);
    }

}
