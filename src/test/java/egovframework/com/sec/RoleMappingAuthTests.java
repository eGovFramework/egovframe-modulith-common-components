package egovframework.com.sec;

import egovframework.com.sec.ram.entity.AuthorRoleRelated;
import egovframework.com.sec.ram.entity.AuthorRoleRelatedId;
import egovframework.com.sec.ram.repository.EgovAuthorRoleRepository;
import egovframework.com.sec.ram.service.AuthorRoleRelatedVO;
import egovframework.com.sec.ram.service.EgovAuthorRoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 권한-역할 매핑의 인증 검증.
 * - 등록·삭제는 로그인 사용자(인증 정보)만 가능해야 한다. 기존에는 인증 검사가 없어
 *   임의 사용자가 다른 사용자의 ROLE 매핑을 바꾸거나 제거할 수 있었다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RoleMappingAuthTests {

    private static final Map<String, String> AUTHOR = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");

    @Autowired
    EgovAuthorRoleService authorRoleService;

    @Autowired
    EgovAuthorRoleRepository authorRoleRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private void upsertAuthor(String authorCode, String now) {
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM MSATNAUTHORINFO WHERE AUTHOR_CODE = ?", Integer.class, authorCode) == 0) {
            jdbcTemplate.update("INSERT INTO MSATNAUTHORINFO (AUTHOR_CODE, AUTHOR_NM, AUTHOR_DC, AUTHOR_CREAT_DE) VALUES (?, ?, ?, ?)",
                    authorCode, "테스트 사용자", "", now);
        }
    }

    private void upsertRole(String roleCode, String now) {
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM MSATNROLEINFO WHERE ROLE_CODE = ?", Integer.class, roleCode) == 0) {
            jdbcTemplate.update("INSERT INTO MSATNROLEINFO (ROLE_CODE, ROLE_NM, ROLE_PTTRN, ROLE_DC, ROLE_TY, ROLE_SORT, ROLE_CREAT_DE) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    roleCode, "테스트 롤", "\\A/test/.*\\Z", "테스트", "url", "1", now);
        }
    }

    @Test
    void insertWithoutUserInfoIsRejected() {
        AuthorRoleRelatedVO vo = new AuthorRoleRelatedVO();
        vo.setAuthorCode("AUTHOR_INSERT");
        vo.setRoleCode("ROLE_INSERT");

        assertThatThrownBy(() -> authorRoleService.insert(vo, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("인증 정보가 없습니다.");
        assertThat(authorRoleRepository.existsById(id("AUTHOR_INSERT", "ROLE_INSERT"))).isFalse();
    }

    @Test
    void deleteWithoutUserInfoIsRejected() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        upsertAuthor("AUTHOR_DELETE", now);
        upsertRole("ROLE_DELETE", now);
        seedMapping("AUTHOR_DELETE", "ROLE_DELETE");

        assertThatThrownBy(() -> authorRoleService.delete(mapping("AUTHOR_DELETE", "ROLE_DELETE"), null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("인증 정보가 없습니다.");
        assertThat(authorRoleRepository.existsById(id("AUTHOR_DELETE", "ROLE_DELETE"))).isTrue();
    }

    @Test
    void authenticatedUserChangesTheMapping() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        upsertAuthor("AUTHOR_CHANGE", now);
        upsertRole("ROLE_CHANGE_OLD", now);
        upsertRole("ROLE_CHANGE_NEW", now);
        seedMapping("AUTHOR_CHANGE", "ROLE_CHANGE_OLD");

        AuthorRoleRelatedVO vo = mapping("AUTHOR_CHANGE", "ROLE_CHANGE_NEW");
        authorRoleService.delete(mapping("AUTHOR_CHANGE", "ROLE_CHANGE_OLD"), AUTHOR);
        AuthorRoleRelatedVO inserted = authorRoleService.insert(vo, AUTHOR);

        assertThat(inserted).isNotNull();
        assertThat(authorRoleRepository.existsById(id("AUTHOR_CHANGE", "ROLE_CHANGE_NEW"))).isTrue();
        assertThat(authorRoleRepository.existsById(id("AUTHOR_CHANGE", "ROLE_CHANGE_OLD"))).isFalse();
    }

    private AuthorRoleRelatedVO mapping(String authorCode, String roleCode) {
        AuthorRoleRelatedVO vo = new AuthorRoleRelatedVO();
        vo.setAuthorCode(authorCode);
        vo.setRoleCode(roleCode);
        return vo;
    }

    private void seedMapping(String authorCode, String roleCode) {
        AuthorRoleRelated entity = new AuthorRoleRelated();
        entity.setAuthorRoleRelatedId(id(authorCode, roleCode));
        authorRoleRepository.save(entity);
    }

    private AuthorRoleRelatedId id(String authorCode, String roleCode) {
        AuthorRoleRelatedId id = new AuthorRoleRelatedId();
        id.setAuthorCode(authorCode);
        id.setRoleCode(roleCode);
        return id;
    }
}
