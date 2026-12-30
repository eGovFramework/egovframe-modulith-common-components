package egovframework.com.sec.rmt;

import egovframework.com.sec.rmt.service.EgovRoleInfoService;
import egovframework.com.sec.rmt.service.RoleInfoVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 롤 등록·수정의 인증 검증.
 * - 등록·수정은 로그인 사용자(인증 정보)만 가능해야 한다. 기존에는 userInfo
 *   파라미터조차 없어 임의 사용자가 역할 마스터 데이터를 바꾸고 있었다.
 * - 조회·삭제는 이미 requireAuthenticated를 거친다. 같은 규칙을 쓰기 경로에 적용한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RoleWriteAuthTests {

    private static final Map<String, String> AUTHOR = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovRoleInfoService roleInfoService;

    @Test
    void insertWithoutUserInfoIsRejected() {
        RoleInfoVO vo = new RoleInfoVO();
        vo.setRoleNm("테스트 롤");
        vo.setRolePttrn("\\A/test/.*\\Z");
        vo.setRoleTy("url");
        vo.setRoleSort("1");

        assertThatThrownBy(() -> roleInfoService.insert(vo, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("인증");
    }

    @Test
    void updateWithoutUserInfoIsRejected() {
        RoleInfoVO vo = new RoleInfoVO();
        vo.setRoleCode("web-000002");
        vo.setRoleNm("바꿀 이름");

        assertThatThrownBy(() -> roleInfoService.update(vo, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("인증");
    }

    @Test
    void insertWithUserInfoSucceeds() {
        RoleInfoVO vo = new RoleInfoVO();
        vo.setRoleNm("테스트 롤");
        vo.setRolePttrn("\\A/test-auth/.*\\Z");
        vo.setRoleTy("url");
        vo.setRoleSort("1");

        RoleInfoVO result = roleInfoService.insert(vo, AUTHOR);

        assertThat(result).isNotNull();
        assertThat(result.getRoleCode()).isNotBlank();
    }
}