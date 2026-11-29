package egovframework.com.sec.gmt.service.impl;

import egovframework.com.sec.gmt.api.AuthorGroupInfoQueryApi;
import egovframework.com.sec.gmt.api.AuthorGroupSort;
import egovframework.com.sec.gmt.api.AuthorGroupSummary;
import egovframework.com.sec.gmt.entity.AuthorGroupInfo;
import egovframework.com.sec.gmt.repository.EgovAuthorGroupInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

@Service("gmtAuthorGroupInfoQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorGroupInfoQueryApiImpl implements AuthorGroupInfoQueryApi {

    private final EgovAuthorGroupInfoRepository repository;

    @Override
    public Page<AuthorGroupSummary> search(String searchCondition, String searchKeyword, Pageable pageable, AuthorGroupSort sort) {
        Sort order = sort == AuthorGroupSort.GROUP_ID_DESC
                ? Sort.by("groupId").descending()
                : Sort.by("groupCreatDe").descending();
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), order);

        Page<AuthorGroupInfo> page;
        if (!ObjectUtils.isEmpty(searchKeyword) && "1".equals(searchCondition)) {
            page = repository.findAll(EgovAuthorGroupInfoSpecification.groupNmContains(searchKeyword), sorted);
        } else {
            page = repository.findAll(sorted);
        }
        return page.map(group -> new AuthorGroupSummary(group.getGroupId(), group.getGroupNm(),
                group.getGroupCreatDe(), group.getGroupDc()));
    }

}
