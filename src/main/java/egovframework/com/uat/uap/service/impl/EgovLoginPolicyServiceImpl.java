package egovframework.com.uat.uap.service.impl;

import egovframework.com.uat.uap.entity.LoginPolicy;
import egovframework.com.uat.uap.repository.EgovLoginPolicyRepository;
import egovframework.com.uat.uap.service.EgovLoginPolicyService;
import egovframework.com.uat.uap.service.LoginPolicyDTO;
import egovframework.com.uat.uap.service.LoginPolicyVO;
import egovframework.com.uat.uap.util.EgovLoginPolicyUtility;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("uapEgovLoginPolicyServiceImpl")
@RequiredArgsConstructor
public class EgovLoginPolicyServiceImpl extends EgovAbstractServiceImpl implements EgovLoginPolicyService {

    private final EgovLoginPolicyRepository repository;
    private final UserLookupApi userLookupApi;

    /**
     * 사용자별 로그인정책 목록. 사용자는 로그인 모듈의 조회 API 로 가져오고, 로그인정책만 이 모듈에서 조회한다.
     */
    @Override
    public Page<LoginPolicyDTO> list(LoginPolicyVO loginPolicyVO, Map<String, String> userInfo) {
        assertAdmin(userInfo);
        Pageable pageable = PageRequest.of(loginPolicyVO.getFirstIndex(), loginPolicyVO.getRecordCountPerPage());
        String searchCondition = loginPolicyVO.getSearchCondition();
        String searchKeyword = loginPolicyVO.getSearchKeyword();

        UserSearch search = UserSearch.none();
        if ("1".equals(searchCondition) && !ObjectUtils.isEmpty(searchKeyword)) {
            search = new UserSearch(null, searchKeyword, null);
        }

        Page<UserSummary> users = userLookupApi.searchUsers(search, pageable, UserSort.USER_ID);
        Map<String, LoginPolicy> policyByUserId = repository.findAllById(users.getContent().stream()
                        .map(UserSummary::userId)
                        .collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(LoginPolicy::getEmployerId, lp -> lp));

        List<LoginPolicyDTO> content = users.getContent().stream().map(user -> {
            LoginPolicy lp = policyByUserId.get(user.userId());

            String regYn = "N";
            String ipInfo = "";
            String dplctPermAt = "";
            String lmttAt = "";
            String lastUpdusrId = "";
            String lastUpdtPnttm = "";

            if (lp != null) {
                regYn = lp.getEmployerId() == null ? "N" : "Y";
                ipInfo = lp.getIpInfo() != null && !lp.getIpInfo().isEmpty() ? lp.getIpInfo() : "";
                dplctPermAt = lp.getDplctPermAt() != null && !lp.getDplctPermAt().isEmpty() ? lp.getDplctPermAt() : "";
                lmttAt = lp.getLmttAt() != null && !lp.getLmttAt().isEmpty() ? lp.getLmttAt() : "";
                lastUpdusrId = lp.getLastUpdusrId() != null && !lp.getLastUpdusrId().isEmpty() ? lp.getLastUpdusrId() : "";
                lastUpdtPnttm = lp.getLastUpdtPnttm() != null
                        ? lp.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        : "";
            }

            return new LoginPolicyDTO(
                    user.userId(),
                    user.userNm(),
                    user.userSe(),
                    ipInfo,
                    dplctPermAt,
                    lmttAt,
                    lastUpdusrId,
                    lastUpdtPnttm,
                    regYn
            );
        }).collect(Collectors.toList());

        return new PageImpl<>(content, pageable, users.getTotalElements());
    }

    @Override
    public LoginPolicyVO detail(LoginPolicyVO loginPolicyVO, Map<String, String> userInfo) {
        assertAdmin(userInfo);
        String employerId = loginPolicyVO.getEmployerId();
        return this.repository.findById(employerId).map(EgovLoginPolicyUtility::entityToVO)
                .orElse(new LoginPolicyVO(
                        employerId,
                        "",
                        "",
                        "",
                        "",
                        LocalDateTime.now(),
                        "",
                        LocalDateTime.now(),
                        "",
                        "N")
                );
    }

    /**
     * EMPLYR_ID(등록 대상 사용자 ID)로 기존 로그인정책을 조회해 존재하면 수정, 없으면 신규 등록으로 분기한다.
     * 클라이언트가 등록/수정 중 어느 화면에서 저장을 눌렀는지에 의존하지 않고 서버가 실제 데이터 존재 여부로 판단한다.
     */
    @Transactional
    @Override
    public LoginPolicyVO save(LoginPolicyVO loginPolicyVO, Map<String, String> userInfo) {
        assertAdmin(userInfo);

        String employerId = loginPolicyVO.getEmployerId();
        Optional<LoginPolicy> existing = this.repository.findById(employerId);

        if (existing.isPresent()) {
            LoginPolicy loginPolicy = existing.get();
            assertRegistrant(loginPolicy.getFrstRegisterId(), userInfo);
            loginPolicy.setIpInfo(loginPolicyVO.getIpInfo());
            loginPolicy.setLmttAt(loginPolicyVO.getLmttAt());
            loginPolicy.setLastUpdusrId(userInfo.get("uniqId"));
            loginPolicy.setLastUpdtPnttm(LocalDateTime.now());
            return EgovLoginPolicyUtility.entityToVO(this.repository.save(loginPolicy));
        }

        LoginPolicy loginPolicy = EgovLoginPolicyUtility.vOToEntity(loginPolicyVO);
        loginPolicy.setFrstRegisterId(userInfo.get("uniqId"));
        loginPolicy.setFrstRegisterPnttm(LocalDateTime.now());
        loginPolicy.setLastUpdusrId(userInfo.get("uniqId"));
        loginPolicy.setLastUpdtPnttm(LocalDateTime.now());
        return EgovLoginPolicyUtility.entityToVO(this.repository.save(loginPolicy));
    }

    @Transactional
    @Override
    public void delete(LoginPolicyVO loginPolicyVO, Map<String, String> userInfo) {
        assertAdmin(userInfo);

        String employerId = loginPolicyVO.getEmployerId();
        LoginPolicy loginPolicy = this.repository.findById(employerId)
                .orElseThrow(() -> new IllegalStateException("삭제 대상 로그인정책을 찾을 수 없습니다."));

        assertRegistrant(loginPolicy.getFrstRegisterId(), userInfo);
        this.repository.delete(loginPolicy);
    }

    private void assertAdmin(Map<String, String> userInfo) {
        String isAdmin = userInfo != null ? userInfo.get("isAdmin") : null;
        if (ObjectUtils.isEmpty(isAdmin)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        // Role-Admin 권한을 가진 사용자만 로그인정책을 조회/등록/수정/삭제할 수 있다.
        if (!"Y".equals(isAdmin)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
    }

    private void assertRegistrant(String frstRegisterId, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        // Role-Admin 권한이 있어도 최초 등록한 사용자 본인이 아니면 수정/삭제할 수 없다.
        if (!Objects.equals(uniqId, frstRegisterId)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
    }

}
