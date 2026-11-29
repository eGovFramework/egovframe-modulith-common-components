package egovframework.com.sec.rgm.service.impl;

import egovframework.com.sec.gmt.api.AuthorGroupInfoQueryApi;
import egovframework.com.sec.gmt.api.AuthorGroupSort;
import egovframework.com.sec.rgm.service.AuthorGroupInfoVO;
import egovframework.com.sec.rgm.service.EgovAuthorGroupInfoService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * 권한그룹 선택 목록. 권한그룹은 권한그룹 모듈의 조회 API 로 가져온다.
 */
@Service("rgmEgovAuthorGroupInfoService")
@RequiredArgsConstructor
public class EgovAuthorGroupInfoServiceImpl extends EgovAbstractServiceImpl implements EgovAuthorGroupInfoService {

    private final AuthorGroupInfoQueryApi authorGroupInfoQueryApi;

    @Override
    public Page<AuthorGroupInfoVO> list(AuthorGroupInfoVO authorGroupInfoVO) {
        Pageable pageable = PageRequest.of(authorGroupInfoVO.getFirstIndex(), authorGroupInfoVO.getRecordCountPerPage());
        return authorGroupInfoQueryApi.search(authorGroupInfoVO.getSearchCondition(), authorGroupInfoVO.getSearchKeyword(),
                        pageable, AuthorGroupSort.GROUP_ID_DESC)
                .map(group -> {
                    AuthorGroupInfoVO vo = new AuthorGroupInfoVO();
                    vo.setGroupId(group.groupId());
                    vo.setGroupNm(group.groupNm());
                    vo.setGroupCreatDe(group.groupCreatDe());
                    vo.setGroupDc(group.groupDc());
                    return vo;
                });
    }

}
