package egovframework.com.uat.uia.security;

import egovframework.com.uat.uia.api.LoginIpPolicy;
import egovframework.com.uat.uia.entity.UserMaster;
import egovframework.com.uat.uia.repository.EgovUserMasterRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.util.List;

/**
 * 로그인 제한 : 폼 로그인 인증 전후에 접속 IP 제한과 로그인 실패 잠금(egov.login.lock)을 적용한다.
 * <ul>
 *   <li>접속 IP 제한 : 로그인정책(LMTT_AT=Y)에 등록된 IP 이외에서의 로그인 차단 (egov.login.lock 과 무관하게 적용)</li>
 *   <li>실패 잠금 : 실패가 lockCount 회에 도달하면 lockMinutes 분 동안 비밀번호 일치 여부와 무관하게 차단</li>
 * </ul>
 */
@Slf4j
public class LoginProtectionAuthenticationManager implements AuthenticationManager {

    private final AuthenticationManager delegate;
    private final ObjectProvider<LoginIpPolicy> loginIpPolicy;
    private final ObjectProvider<EgovUserMasterRepository> userMasterRepository;
    private final ObjectProvider<LoginFailureCounter> failureCounter;
    private final boolean lockEnabled;
    private final int lockCount;
    private final Duration lockDuration;

    public LoginProtectionAuthenticationManager(AuthenticationManager delegate,
                                                ObjectProvider<LoginIpPolicy> loginIpPolicy,
                                                ObjectProvider<EgovUserMasterRepository> userMasterRepository,
                                                ObjectProvider<LoginFailureCounter> failureCounter,
                                                boolean lockEnabled, int lockCount, long lockMinutes) {
        this.delegate = delegate;
        this.loginIpPolicy = loginIpPolicy;
        this.userMasterRepository = userMasterRepository;
        this.failureCounter = failureCounter;
        this.lockEnabled = lockEnabled;
        this.lockCount = lockCount;
        this.lockDuration = Duration.ofMinutes(lockMinutes);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (!(authentication instanceof UsernamePasswordAuthenticationToken)
                || ObjectUtils.isEmpty(authentication.getName())) {
            return delegate.authenticate(authentication);
        }

        // 로그인 화면은 username 에 사용자구분(USER_SE)+아이디를 전송한다.
        String username = authentication.getName();

        if (isIpRestricted(username)) {
            log.debug("login refused by ip policy");
            throw new LoginIpRestrictedException("Login is refused by login policy");
        }
        // 로그인 실패 잠금을 쓰지 않으면 계정 잠금은 적용하지 않는다.
        if (!lockEnabled) {
            return delegate.authenticate(authentication);
        }
        LoginFailureCounter counter = failureCounter.getObject();
        // 잠긴 계정은 비밀번호 일치 여부와 무관하게 차단 (잠금 우회 방지)
        if (counter.isLocked(username, lockCount)) {
            throw new LockedException("Account is locked by login failures");
        }

        try {
            Authentication result = delegate.authenticate(authentication);
            counter.clear(username);
            return result;
        } catch (AuthenticationException e) {
            if (counter.recordFailure(username, lockCount, lockDuration)) {
                throw new LockedException("Account is locked by login failures", e);
            }
            throw e;
        }
    }

    private boolean isIpRestricted(String username) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return false;
        }
        HttpServletRequest request = attributes.getRequest();
        // 요청 파라미터(userSe)를 신뢰하지 않고 DB 의 사용자 정보로 아이디를 확인한다.
        List<UserMaster> users = userMasterRepository.getObject().findByLoginName(username);
        LoginIpPolicy policy = loginIpPolicy.getObject();
        return users.stream().anyMatch(user -> policy.isRestricted(user.getUserId(), request.getRemoteAddr()));
    }

}
