package egovframework.com.sec.rgm.service;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface EgovAuthorGroupService {

    Page<AuthorGroupDTO> list(AuthorGroupVO authorGroupVO);

    List<AuthorInfoVO> authorInfoList();

    AuthorGroupVO insert(AuthorGroupVO authorGroupVO);

    AuthorGroupVO update(AuthorGroupVO authorGroupVO);

    void delete(AuthorGroupVO authorGroupVO, Map<String, String> userInfo);

    /**
     * 여러 사용자의 권한을 한 트랜잭션으로 등록·수정한다. 하나라도 실패하면 전체를 되돌린다.
     */
    void insertOrUpdateList(String[] userIds, String[] mberTyCodes, String[] authorCodes, String[] regYns, AuthorGroupVO authorGroupVO);

    /**
     * 여러 사용자의 권한을 한 트랜잭션으로 삭제한다.
     */
    void deleteList(String[] userIds, AuthorGroupVO authorGroupVO, Map<String, String> userInfo);

}
