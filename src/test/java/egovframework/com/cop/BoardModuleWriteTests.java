package egovframework.com.cop;

import egovframework.com.cop.bls.service.BbsMasterVO;
import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.service.EgovBoardService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 게시판 모듈 간 쓰기 검증.
 * - 블로그 게시판 등록은 게시판관리(bbs) 모듈 API 를 통해 게시판(마스터)과 옵션을 만든다.
 * - 게시글 등록 시 BoardEvent 를 받은 search 모듈이 같은 트랜잭션에 검색엔진 연계 대기(P) 로그를 기록한다.
 * 테스트마다 롤백하므로 커밋 후 비동기 색인(OpenSearch)은 실행되지 않는다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = "opensearch.synclog.enabled=true")
@Transactional
class BoardModuleWriteTests {

    private static final Map<String, String> WEBMASTER = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    egovframework.com.cop.bls.service.EgovBbsMasterService blogBbsMasterService;

    @Autowired
    EgovBoardService boardService;

    @Autowired
    EntityManager entityManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void blogBoardIsCreatedThroughBoardMasterModule() {
        BbsMasterVO vo = new BbsMasterVO();
        vo.setBbsNm("블로그 게시판");
        vo.setBbsIntrcn("소개");
        vo.setBbsTyCode("BBST02");
        vo.setReplyPosblAt("Y");
        vo.setFileAtchPosblAt("N");
        vo.setAtchPosblFileNumber(0);
        vo.setUseAt("Y");
        vo.setBlogId("BLOG_000000000000099");
        vo.setBlogAt("Y");
        vo.setBbsOption("2");

        BbsMasterVO result = blogBbsMasterService.insert(vo, WEBMASTER);
        entityManager.flush();

        assertThat(result).isNotNull();
        assertThat(jdbcTemplate.queryForMap(
                "SELECT BLOG_ID, FRST_REGISTER_ID FROM COMTNBBSMASTER WHERE BBS_ID = ?", result.getBbsId()))
                .containsEntry("BLOG_ID", "BLOG_000000000000099")
                .containsEntry("FRST_REGISTER_ID", "USRCNFRM_99999999999");
        assertThat(jdbcTemplate.queryForMap(
                "SELECT ANSWER_AT, STSFDG_AT FROM COMTNBBSMASTEROPTN WHERE BBS_ID = ?", result.getBbsId()))
                .containsEntry("ANSWER_AT", "Y")
                .containsEntry("STSFDG_AT", "N");
    }

    // 첫 게시글 채번 시 선행 INSERT가 커밋될 수 있어 일반·블로그·커뮤니티의 기본 게시판을 사용한다.
    @ParameterizedTest
    @ValueSource(strings = {
            "BBSMSTR_000000000001DEFAULTBBS",
            "BBSMSTR_000000000002DEFAULTBLG",
            "BBSMSTR_000000000003DEFAULTCMY"
    })
    void boardInsertRecordsPendingSyncLogInSearchModule(String bbsId) throws Exception {
        BbsVO vo = new BbsVO();
        vo.setBbsId(bbsId);
        vo.setNttSj("검색 연계 게시글");
        vo.setNttCn("<p>본문</p>");

        BbsVO result = boardService.insert(vo, List.of(), WEBMASTER);
        entityManager.flush();

        assertThat(jdbcTemplate.queryForMap(
                "SELECT TRIM(BBS_ID) AS BBS_ID, SYNC_STTUS_CODE FROM COMTNBBSSYNCLOG WHERE NTT_ID = ?", result.getNttId()))
                .containsEntry("BBS_ID", bbsId)
                .containsEntry("SYNC_STTUS_CODE", "P");
    }

}
