package egovframework.com.sec.rgm.service.impl;

import egovframework.com.sec.ram.api.AuthorInfoQueryApi;
import egovframework.com.sec.rgm.entity.Emplyrscrtyestbs;
import egovframework.com.sec.rgm.repository.EgovAuthorGroupRepository;
import egovframework.com.sec.rgm.service.AuthorGroupDTO;
import egovframework.com.sec.rgm.service.AuthorGroupVO;
import egovframework.com.sec.rgm.service.AuthorInfoVO;
import egovframework.com.sec.rgm.service.EgovAuthorGroupService;
import egovframework.com.sec.rgm.util.EgovAuthorGroupUtility;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uat.uia.api.UserSearch;
import egovframework.com.uat.uia.api.UserSort;
import egovframework.com.uat.uia.api.UserSummary;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("rgmEgovAuthorGroupService")
@RequiredArgsConstructor
public class EgovAuthorGroupServiceImpl extends EgovAbstractServiceImpl implements EgovAuthorGroupService {

    private final EgovAuthorGroupRepository repository;
    private final AuthorInfoQueryApi authorInfoQueryApi;
    private final UserLookupApi userLookupApi;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService;

    /**
     * 사용자별 권한 설정 목록. 사용자는 로그인 모듈의 조회 API 로 가져오고, 권한 설정만 이 모듈에서 조회한다.
     */
    @Override
    public Page<AuthorGroupDTO> list(AuthorGroupVO authorGroupVO) {
        Pageable pageable = PageRequest.of(authorGroupVO.getFirstIndex(), authorGroupVO.getRecordCountPerPage());
        String searchCondition = authorGroupVO.getSearchCondition();
        String searchKeyword = authorGroupVO.getSearchKeyword();

        Map<String, String> mappedCodeNames = cmmnDetailCodeLookupService.list("COM012").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));

        // 검색 조건
        UserSearch search = UserSearch.none();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            search = new UserSearch(searchKeyword, null, null);
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            search = new UserSearch(null, searchKeyword, null);
        } else if ("3".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            search = new UserSearch(null, null, searchKeyword);
        }

        // 사용자구분(GNR → USR01, ENT → USR02, 그 외 USR03) 순
        Page<UserSummary> users = userLookupApi.searchUsers(search, pageable, UserSort.USER_SE);

        Map<String, Emplyrscrtyestbs> authByEsntlId = repository.findAllById(users.getContent().stream()
                        .map(UserSummary::esntlId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Emplyrscrtyestbs::getScrtyDtrmnTrgetId, a -> a));

        List<AuthorGroupDTO> content = users.getContent().stream().map(u -> {
            Emplyrscrtyestbs a = authByEsntlId.get(u.esntlId());
            String mappedCode;
            switch (Objects.requireNonNull(u.userSe())) {
                case "GNR":
                    mappedCode = "USR01";
                    break;
                case "ENT":
                    mappedCode = "USR02";
                    break;
                default:
                    mappedCode = "USR03";
                    break;
            }

            return new AuthorGroupDTO(
                    u.userId(),
                    u.userNm(),
                    u.groupId(),
                    mappedCode,
                    mappedCodeNames.get(mappedCode),
                    a != null ? a.getAuthorCode() : null,
                    a != null && a.getScrtyDtrmnTrgetId() != null ? "Y" : "N",
                    u.esntlId()
            );
        }).collect(Collectors.toList());

        return new PageImpl<>(content, pageable, users.getTotalElements());
    }

    @Override
    public List<AuthorInfoVO> authorInfoList() {
        return authorInfoQueryApi.findAll().stream().map(author -> {
            AuthorInfoVO authorInfoVO = new AuthorInfoVO();
            authorInfoVO.setAuthorCode(author.authorCode());
            authorInfoVO.setAuthorNm(author.authorNm());
            authorInfoVO.setAuthorDc(author.authorDc());
            authorInfoVO.setAuthorCreatDe(author.authorCreatDe());
            return authorInfoVO;
        }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public AuthorGroupVO insert(AuthorGroupVO authorGroupVO) {
        Emplyrscrtyestbs emplyrscrtyestbs = EgovAuthorGroupUtility.authorGroupVOToEntity(authorGroupVO);
        return EgovAuthorGroupUtility.authorGroupEntityToVO(repository.save(emplyrscrtyestbs));
    }

    @Transactional
    @Override
    public AuthorGroupVO update(AuthorGroupVO authorGroupVO) {
        Emplyrscrtyestbs emplyrscrtyestbs = EgovAuthorGroupUtility.authorGroupVOToEntity(authorGroupVO);
        return repository.findById(emplyrscrtyestbs.getScrtyDtrmnTrgetId())
                .map(result -> {
                    result.setMberTyCode(emplyrscrtyestbs.getMberTyCode());
                    result.setAuthorCode(emplyrscrtyestbs.getAuthorCode());
                    return repository.save(result);
                })
                .map(EgovAuthorGroupUtility::authorGroupEntityToVO).orElse(null);
    }

    @Transactional
    @Override
    public void delete(AuthorGroupVO authorGroupVO, Map<String, String> userInfo) {
        requireAuthenticated(userInfo);
        String scrtyDtrmnTrgetId = authorGroupVO.getScrtyDtrmnTrgetId();
        repository.deleteById(scrtyDtrmnTrgetId);
    }

    @Transactional
    @Override
    public void insertOrUpdateList(String[] userIds, String[] mberTyCodes, String[] authorCodes, String[] regYns, AuthorGroupVO authorGroupVO) {
        for (int i = 0; i < userIds.length; i++) {
            authorGroupVO.setScrtyDtrmnTrgetId(userIds[i]);
            authorGroupVO.setMberTyCode(mberTyCodes[i]);
            authorGroupVO.setAuthorCode(authorCodes[i]);

            if ("N".equals(regYns[i])) {
                this.insert(authorGroupVO);
            } else {
                this.update(authorGroupVO);
            }
        }
    }

    @Transactional
    @Override
    public void deleteList(String[] userIds, AuthorGroupVO authorGroupVO, Map<String, String> userInfo) {
        for (String userId : userIds) {
            authorGroupVO.setScrtyDtrmnTrgetId(userId);
            this.delete(authorGroupVO, userInfo);
        }
    }

    private void requireAuthenticated(Map<String, String> userInfo) {
        if (userInfo == null || ObjectUtils.isEmpty(userInfo.get("uniqId"))) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        // 권한 그룹 매핑은 인증된 사용자만 삭제
    }

}
