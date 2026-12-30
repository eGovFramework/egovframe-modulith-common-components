package egovframework.com.sec.ram.service.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.sec.ram.entity.AuthorRoleRelated;
import egovframework.com.sec.ram.entity.QAuthorRoleRelated;
import egovframework.com.sec.ram.repository.EgovAuthorRoleRepository;
import egovframework.com.sec.ram.service.AuthorRoleRelatedVO;
import egovframework.com.sec.ram.service.EgovAuthorRoleService;
import egovframework.com.sec.ram.service.RoleInfoDTO;
import egovframework.com.sec.ram.util.EgovAuthorInfoUtility;
import egovframework.com.sec.rmt.api.RoleInfoQueryApi;
import egovframework.com.sec.rmt.api.RoleSummary;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("ramEgovAuthorRoleService")
@RequiredArgsConstructor
public class EgovAuthorRoleServiceImpl extends EgovAbstractServiceImpl implements EgovAuthorRoleService {

    private final EgovAuthorRoleRepository repository;
    private final JPAQueryFactory queryFactory;
    private final RoleInfoQueryApi roleInfoQueryApi;

    /**
     * 롤 목록과 검색어(권한코드)에 대한 매핑 여부. 롤은 롤 모듈의 조회 API 로 가져오고, 매핑은 이 모듈에서 조회한다.
     */
    @Override
    public Page<RoleInfoDTO> list(AuthorRoleRelatedVO authorRoleRelatedVO) {
        Pageable pageable = PageRequest.of(authorRoleRelatedVO.getFirstIndex(), authorRoleRelatedVO.getRecordCountPerPage());
        String searchKeyword = authorRoleRelatedVO.getSearchKeyword();

        Page<RoleSummary> roles = roleInfoQueryApi.page(pageable);
        Map<String, AuthorRoleRelated> relatedByRoleCode = authorRoleRelated(searchKeyword,
                roles.getContent().stream().map(RoleSummary::roleCode).collect(Collectors.toList()));

        List<RoleInfoDTO> content = roles.getContent().stream().map(r -> {
            AuthorRoleRelated ar = relatedByRoleCode.get(r.roleCode());

            String authorRelated = "N";
            String creatDt = null;

            if (ar != null && ar.getAuthorRoleRelatedId() != null) {
                authorRelated = "Y";
                if (ar.getCreatDt() != null) {
                    creatDt = ar.getCreatDt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } else {
                    creatDt = "''";
                }
            }

            return new RoleInfoDTO(
                    r.roleCode(),
                    r.roleNm(),
                    r.rolePttrn(),
                    r.roleDc(),
                    r.roleTy(),
                    r.roleSort(),
                    authorRelated,
                    creatDt
            );
        }).collect(Collectors.toList());

        return new PageImpl<>(content, pageable, roles.getTotalElements());
    }

    private Map<String, AuthorRoleRelated> authorRoleRelated(String authorCode, List<String> roleCodes) {
        if (authorCode == null || roleCodes.isEmpty()) {
            return Map.of();
        }
        QAuthorRoleRelated authorRoleRelated = QAuthorRoleRelated.authorRoleRelated;
        return queryFactory.selectFrom(authorRoleRelated)
                .where(authorRoleRelated.authorRoleRelatedId.authorCode.eq(authorCode)
                        .and(authorRoleRelated.authorRoleRelatedId.roleCode.in(roleCodes)))
                .fetch()
                .stream()
                .collect(Collectors.toMap(ar -> ar.getAuthorRoleRelatedId().getRoleCode(), ar -> ar, (first, second) -> first));
    }

    @Transactional
    @Override
    public AuthorRoleRelatedVO insert(AuthorRoleRelatedVO authorRoleRelatedVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);
        AuthorRoleRelated authorRoleRelated = EgovAuthorInfoUtility.authorRoleRelatedVOToEntity(authorRoleRelatedVO);
        authorRoleRelated.setCreatDt(LocalDateTime.now());
        return EgovAuthorInfoUtility.authorRoleRelatedEntityToVO(repository.save(authorRoleRelated));
    }

    @Transactional
    @Override
    public boolean delete(AuthorRoleRelatedVO authorRoleRelatedVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);
        AuthorRoleRelated authorRoleRelated = EgovAuthorInfoUtility.authorRoleRelatedVOToEntity(authorRoleRelatedVO);
        repository.delete(authorRoleRelated);
        return !repository.existsById(authorRoleRelated.getAuthorRoleRelatedId());
    }

    private static void assertAuthenticated(Map<String, String> userInfo) {
        if (userInfo == null || ObjectUtils.isEmpty(userInfo.get("uniqId"))) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
    }

}
