package egovframework.com.sec.ram.service;

import egovframework.com.sec.ram.service.impl.EgovAuthorRoleServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 권한-역할 매핑 조회 검증.
 * 기존에는 목록 조회에서 검색어를 작성자 코드처럼 사용해, 검색어가 작성자 코드와
 * 다르면 매핑이 조회되지 않아 모든 롤이 "미매핑"(authorRelated=N)으로 표시됐다.
 * 검색어와 무관하게 요청한 작성자 코드로 매핑을 조회해야 한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:authorRoleMapping;shutdown=true",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql",
        "opensearch.synclog.enabled=false"
})
@DirtiesContext
class AuthorRoleMappingLookupTests {

    @Autowired
    EgovAuthorRoleServiceImpl service;

    @Test
    void mappingIsLookedUpByAuthorCodeNotSearchKeyword() {
        AuthorRoleRelatedVO vo = new AuthorRoleRelatedVO();
        vo.setAuthorCode("ROLE_ADMIN");
        vo.setSearchKeyword("로그인정책");
        vo.setPageIndex(1);
        vo.setRecordCountPerPage(10);

        Page<RoleInfoDTO> page = service.list(vo);

        // 검색어가 작성자 코드와 달라도(“로그인정책”) 작성자 CODE로 매핑을 조회한다.
        // 수정 전: 검색어를 작성자 코드로 사용해 매핑이 안 되고 모두 N.
        assertThat(page.getContent())
                .anySatisfy(dto -> {
                    assertThat(dto.getRoleCode()).isEqualTo("web-000012");
                    assertThat(dto.getRegYn()).isEqualTo("Y");
                });
    }
}