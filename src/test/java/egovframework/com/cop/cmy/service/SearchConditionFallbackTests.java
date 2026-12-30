package egovframework.com.cop.cmy.service;

import egovframework.com.cop.bls.service.BlogDTO;
import egovframework.com.cop.bls.service.BlogVO;
import egovframework.com.cop.bls.service.EgovBlogService;
import egovframework.com.cop.cmy.service.impl.EgovCommunityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class SearchConditionFallbackTests {

    @Autowired
    EgovCommunityServiceImpl communityService;

    @Autowired
    EgovBlogService blogService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM COMTNCMMNTY WHERE CMMNTY_ID = 'TEST_SEARCH_CMMNTY'");
        jdbcTemplate.update("DELETE FROM COMTNBLOG WHERE BLOG_ID = 'TEST_SEARCH_BLOG'");
        jdbcTemplate.update("INSERT INTO COMTNCMMNTY (CMMNTY_ID, CMMNTY_NM, CMMNTY_INTRCN, USE_AT, "
                + "REGIST_SE_CODE, TMPLAT_ID, FRST_REGIST_PNTTM, FRST_REGISTER_ID) "
                + "VALUES ('TEST_SEARCH_CMMNTY', '테스트 커뮤니티', '테스트', 'Y', '01', 'TMPLAT_CMNTY_DEFAULT', "
                + "CURRENT_TIMESTAMP, 'TEST1')");
        jdbcTemplate.update("INSERT INTO COMTNBLOG (BLOG_ID, BLOG_NM, BLOG_INTRCN, USE_AT, "
                + "TMPLAT_ID, FRST_REGIST_PNTTM, FRST_REGISTER_ID) "
                + "VALUES ('TEST_SEARCH_BLOG', '테스트 블로그', '테스트', 'Y', 'TMPLAT_BOARD_DEFAULT', "
                + "CURRENT_TIMESTAMP, 'TEST1')");
    }

    @Test
    void communityListAppliesKeywordFilterWhenConditionUnmapped() {
        CommunityVO communityVO = new CommunityVO();
        communityVO.setSearchCondition("2");
        communityVO.setSearchKeyword("테스트");
        communityVO.setFirstIndex(0);
        communityVO.setRecordCountPerPage(10);
        Page<CommunityDTO> page = communityService.list(communityVO);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void blogListAppliesKeywordFilterWhenConditionUnmapped() {
        BlogVO blogVO = new BlogVO();
        blogVO.setSearchCondition("2");
        blogVO.setSearchKeyword("테스트");
        blogVO.setFirstIndex(0);
        blogVO.setRecordCountPerPage(10);
        Page<BlogDTO> page = blogService.list(blogVO);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getTotalElements()).isEqualTo(1);
    }
}
