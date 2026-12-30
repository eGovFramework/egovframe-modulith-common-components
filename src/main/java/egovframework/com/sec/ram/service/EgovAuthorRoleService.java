package egovframework.com.sec.ram.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovAuthorRoleService {

    Page<RoleInfoDTO> list(AuthorRoleRelatedVO authorRoleRelatedVO);

    AuthorRoleRelatedVO insert(AuthorRoleRelatedVO authorRoleRelatedVO, Map<String, String> userInfo);

    boolean delete(AuthorRoleRelatedVO authorRoleRelatedVO, Map<String, String> userInfo);

}
