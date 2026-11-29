package egovframework.com.sec.rmt.service.impl;

import egovframework.com.sec.rmt.api.RoleInfoQueryApi;
import egovframework.com.sec.rmt.api.RoleSummary;
import egovframework.com.sec.rmt.repository.EgovRoleInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("rmtRoleInfoQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleInfoQueryApiImpl implements RoleInfoQueryApi {

    private final EgovRoleInfoRepository repository;

    @Override
    public Page<RoleSummary> page(Pageable pageable) {
        return repository.findAll(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("roleCode").ascending()))
                .map(role -> new RoleSummary(role.getRoleCode(), role.getRoleNm(), role.getRolePttrn(), role.getRoleDc(),
                        role.getRoleTy(), role.getRoleSort()));
    }

}
