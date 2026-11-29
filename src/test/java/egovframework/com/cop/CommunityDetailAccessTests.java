package egovframework.com.cop;

import egovframework.com.cop.cmy.service.CommunityVO;
import egovframework.com.cop.cmy.service.EgovCommunityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 커뮤니티 상세는 회원 여부와 관계없이 로그인 사용자 모두 조회한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CommunityDetailAccessTests {

    private static final String CMMNTY_ID = "CMMNTY_0000000000001";

    @Autowired
    EgovCommunityService communityService;

    private static CommunityVO community() {
        CommunityVO communityVO = new CommunityVO();
        communityVO.setCmmntyId(CMMNTY_ID);
        return communityVO;
    }

    @Test
    void nonMemberCanViewDetail() {
        assertThat(communityService.detail(community(), Map.of("uniqId", "USRCNFRM_00000000000")))
                .isNotNull()
                .satisfies(dto -> assertThat(dto.getCmmntyNm()).isEqualTo("기본커뮤니티"));
    }

    @Test
    void anonymousCannotViewDetail() {
        assertThat(communityService.detail(community(), Map.of())).isNull();
    }

}
