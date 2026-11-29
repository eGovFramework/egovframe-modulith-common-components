package egovframework.com.uat.uia.security;

import org.springframework.security.core.AuthenticationException;

/**
 * 로그인정책에 등록된 IP 이외에서의 로그인 시도
 */
public class LoginIpRestrictedException extends AuthenticationException {

    private static final long serialVersionUID = 1L;

    public LoginIpRestrictedException(String msg) {
        super(msg);
    }

}
