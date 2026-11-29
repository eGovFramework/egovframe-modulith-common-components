package egovframework.com.uat.uap.service.impl;

import egovframework.com.uat.uap.repository.EgovLoginPolicyRepository;
import egovframework.com.uat.uia.api.LoginIpPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

/**
 * 로그인정책 기반 접속 IP 제한 : 정책(LMTT_AT=Y)에 등록된 IP 이외에서의 로그인을 차단한다.
 * (공통컴포넌트 EgovLoginPolicyFilter 와 동일)
 */
@Service("uapLoginIpPolicy")
@RequiredArgsConstructor
public class LoginIpPolicyImpl implements LoginIpPolicy {

    private final EgovLoginPolicyRepository repository;

    @Transactional(readOnly = true)
    @Override
    public boolean isRestricted(String userId, String remoteAddr) {
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(remoteAddr)) {
            return false;
        }
        return repository.findById(userId)
                .map(policy -> "Y".equals(policy.getLmttAt()) && !remoteAddr.equals(policy.getIpInfo()))
                .orElse(false);
    }

}
