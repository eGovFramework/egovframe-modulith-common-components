package egovframework.com.uat.uap.service;

import egovframework.com.uat.uap.repository.EgovLoginPolicyRepository;
import egovframework.com.uat.uap.service.impl.EgovLoginPolicyServiceImpl;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uat.uia.api.UserSearch;
import egovframework.com.uat.uia.api.UserSort;
import egovframework.com.uat.uia.api.UserSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 로그인정책 목록의 검색 조건 매핑 검증.
 * "1"(사용자ID) 조건이 사용자명이 아닌 사용자ID로 검색해야 한다.
 */
class LoginPolicySearchMappingTests {

    private EgovLoginPolicyRepository repository;
    private UserLookupApi userLookupApi;
    private EgovLoginPolicyServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(EgovLoginPolicyRepository.class);
        userLookupApi = mock(UserLookupApi.class);
        service = new EgovLoginPolicyServiceImpl(repository, userLookupApi);
    }

    @Test
    void userIdSearchConditionMapsToUserIdKeyword() {
        LoginPolicyVO vo = new LoginPolicyVO();
        vo.setSearchCondition("1");
        vo.setSearchKeyword("TEST");
        vo.setPageIndex(1);
        vo.setRecordCountPerPage(10);

        when(userLookupApi.searchUsers(any(UserSearch.class), any(PageRequest.class), eq(UserSort.USER_ID)))
                .thenReturn(new PageImpl<>(List.of()));

        service.list(vo, Map.of("uniqId", "ADMIN", "isAdmin", "Y"));

        ArgumentCaptor<UserSearch> captor = ArgumentCaptor.forClass(UserSearch.class);
        verify(userLookupApi).searchUsers(captor.capture(), any(PageRequest.class), eq(UserSort.USER_ID));

        UserSearch search = captor.getValue();
        assertThat(search.userIdKeyword()).isEqualTo("TEST");
        assertThat(search.userNmKeyword()).isNull();
        assertThat(search.groupId()).isNull();
    }
}