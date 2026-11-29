package egovframework.com.cmm.security;

import egovframework.com.uat.uia.api.UserBasicInfo;
import egovframework.com.uat.uia.api.UserLookupApi;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

/**
 * 인증 컨텍스트의 로그인 사용자 정보 조회 (userId, userName, uniqId, isAdmin)
 */
@Component
@RequiredArgsConstructor
public class LoginUserContextResolver {

    private final UserLookupApi userLookupApi;

    public Map<String, String> resolve(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || ObjectUtils.isEmpty(authentication.getName())
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "인증 정보가 없습니다.");
        }

        UserBasicInfo userBasicInfo = userLookupApi.findByUserId(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "인증 정보가 없습니다."));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("userId", userBasicInfo.userId());
        userInfo.put("userName", userBasicInfo.userNm());
        userInfo.put("uniqId", userBasicInfo.esntlId());
        userInfo.put("isAdmin", isAdmin ? "Y" : "N");
        return userInfo;
    }
}
