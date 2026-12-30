package egovframework.com.cop.cmy.service;

import egovframework.com.cop.bls.service.BlogDTO;
import egovframework.com.cop.bls.service.BlogVO;
import egovframework.com.cop.bls.service.EgovBlogService;
import egovframework.com.cop.cmy.service.impl.EgovCommunityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class ListTemplateNmTests {

    @Autowired
    EgovCommunityServiceImpl communityService;

    @Autowired
    EgovBlogService blogService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        // 테스트 데이터 정리 후 생성 — 기존 템플릿 사용
        jdbcTemplate.update("DELETE FROM COMTNCMMNTY WHERE CMMNTY_ID = 'TEST_COMMUNITY'");
        jdbcTemplate.update("DELETE FROM COMTNBLOG WHERE BLOG_ID = 'TEST_BLOG'");
        jdbcTemplate.update("INSERT INTO COMTNCMMNTY (CMMNTY_ID, CMMNTY_NM, CMMNTY_INTRCN, USE_AT, "
                + "REGIST_SE_CODE, TMPLAT_ID, FRST_REGIST_PNTTM, FRST_REGISTER_ID) "
                + "VALUES ('TEST_COMMUNITY', '테스트 커뮤니티', '테스트', 'Y', '01', 'TMPLAT_CMNTY_DEFAULT', "
                + "CURRENT_TIMESTAMP, 'TEST1')");
        jdbcTemplate.update("INSERT INTO COMTNBLOG (BLOG_ID, BLOG_NM, BLOG_INTRCN, USE_AT, "
                + "TMPLAT_ID, FRST_REGIST_PNTTM, FRST_REGISTER_ID) "
                + "VALUES ('TEST_BLOG', '테스트 블로그', '테스트', 'Y', 'TMPLAT_BOARD_DEFAULT', "
                + "CURRENT_TIMESTAMP, 'TEST1')");
    }

    @Test
    void communityListReturnsTemplateNameInsteadOfEmpty() {
        CommunityVO communityVO = new CommunityVO();
        communityVO.setSearchCondition("1");
        communityVO.setSearchKeyword("테스트");
        communityVO.setFirstIndex(0);
        communityVO.setRecordCountPerPage(10);
        Page<CommunityDTO> page = communityService.list(communityVO);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().get(0).getTmplatNm()).isEqualTo("커뮤니티 기본템플릿");
    }

    @Test
    void blogListReturnsTemplateNameInsteadOfEmpty() {
        BlogVO blogVO = new BlogVO();
        blogVO.setSearchCondition("1");
        blogVO.setSearchKeyword("테스트");
        blogVO.setFirstIndex(0);
        blogVO.setRecordCountPerPage(10);
        Page<BlogDTO> page = blogService.list(blogVO);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().get(0).getTmplatNm()).isEqualTo("게시판 기본템플릿");
    }
}