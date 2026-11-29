package egovframework.com.cmm.security.ownership;

import egovframework.com.uat.uia.api.UserBasicInfo;
import egovframework.com.uat.uia.api.UserLookupApi;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 로그인 사용자가 리소스의 등록자인지, 수정·삭제할 수 있는 상태인지 확인한다.
 */
@Component
public class OwnershipVerifier {

    public static final String NOT_OWNER_MESSAGE_CODE = "fail.ownership.msg";
    private final Map<String, OwnershipResolver> resolvers;
    private final UserLookupApi userLookupApi;

    public OwnershipVerifier(List<OwnershipResolver> resolvers, UserLookupApi userLookupApi) {
        this.resolvers = resolvers.stream()
                .collect(Collectors.toMap(OwnershipResolver::resource, Function.identity()));
        this.userLookupApi = userLookupApi;
    }

    public boolean supports(String resource) {
        return resource != null && resolvers.containsKey(resource);
    }

    /**
     * @return 수정·삭제할 수 없으면 안내메시지 코드(등록자 아님: fail.ownership.msg, 그 외 리소스별 잠금 사유), 가능하면 빈 값
     */
    @Transactional(readOnly = true)
    public Optional<String> findDeniedMessageCode(String resource, Map<String, Object> keys, Authentication authentication) {
        if (!isOwner(resource, keys, authentication)) {
            return Optional.of(NOT_OWNER_MESSAGE_CODE);
        }
        return resolver(resource).findLockedMessageCode(keys);
    }

    @Transactional(readOnly = true)
    public boolean isOwner(String resource, Map<String, Object> keys, Authentication authentication) {
        OwnershipResolver resolver = resolver(resource);
        if (authentication == null || !authentication.isAuthenticated()
                || ObjectUtils.isEmpty(authentication.getName())
                || "anonymousUser".equals(authentication.getName())) {
            return false;
        }
        String uniqId = userLookupApi.findByUserId(authentication.getName())
                .map(UserBasicInfo::esntlId)
                .orElse(null);
        if (ObjectUtils.isEmpty(uniqId)) {
            return false;
        }
        return resolver.findOwnerId(keys)
                .map(ownerId -> Objects.equals(uniqId, ownerId))
                .orElse(false);
    }

    private OwnershipResolver resolver(String resource) {
        OwnershipResolver resolver = resolvers.get(resource);
        if (resolver == null) {
            throw new IllegalArgumentException("Unknown ownership resource: " + resource);
        }
        return resolver;
    }

}
