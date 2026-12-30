package egovframework.com.sec.ram;

import egovframework.com.sec.ram.service.AuthorInfoVO;
import egovframework.com.sec.ram.service.EgovAuthorManageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 권한자 등록·수정의 인증 검증.
 * - 등록·수정은 로그인 사용자(인증 정보)만 가능해야 한다. 기존에는 userInfo
 *   파라미터조차 없어 임의 사용자가 권한자 마스터 데이터를 등록·변경할 수 있었다.
 * - 조회·삭제는 이미 requireAuthenticated를 거친다. 같은 규칙을 쓰기 경로에 적용한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AuthorInfoWriteAuthTests {

    private static final Map<String, String> AUTHOR = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovAuthorManageService authorManageService;

    @Test
    void insertWithoutUserInfoIsRejected() {
        AuthorInfoVO vo = new AuthorInfoVO();
        vo.setAuthorCode("AUTH_TEST_001");
        vo.setAuthorNm("테스트 권한자");

        assertThatThrownBy(() -> authorManageService.insert(vo, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("인증");
    }

    @Test
    void updateWithoutUserInfoIsRejected() {
        AuthorInfoVO vo = new AuthorInfoVO();
        vo.setAuthorCode("AUTH_TEST_001");
        vo.setAuthorNm("바꿀 이름");

        assertThatThrownBy(() -> authorManageService.update(vo, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("인증");
    }

    @Test
    void insertWithUserInfoSucceeds() {
        AuthorInfoVO vo = new AuthorInfoVO();
        vo.setAuthorCode("AUTH_TEST_002");
        vo.setAuthorNm("테스트 권한자2");

        AuthorInfoVO result = authorManageService.insert(vo, AUTHOR);

        assertThat(result).isNotNull();
        assertThat(result.getAuthorCode()).isEqualTo("AUTH_TEST_002");
    }
}