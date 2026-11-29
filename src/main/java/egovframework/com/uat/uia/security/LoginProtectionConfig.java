package egovframework.com.uat.uia.security;

import egovframework.com.uat.uia.api.LoginIpPolicy;
import egovframework.com.uat.uia.repository.EgovUserMasterRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;

/**
 * egovframe-boot-starter-security 의 AuthenticationManager 를 로그인 제한 처리로 감싼다.
 */
@Configuration
public class LoginProtectionConfig {

    private static final String AUTHENTICATION_MANAGER_BEAN = "authenticationManager";

    @Bean
    public static BeanPostProcessor loginProtectionAuthenticationManagerPostProcessor(
            Environment environment,
            ObjectProvider<LoginIpPolicy> loginIpPolicy,
            ObjectProvider<EgovUserMasterRepository> userMasterRepository,
            ObjectProvider<LoginFailureCounter> failureCounter) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (!AUTHENTICATION_MANAGER_BEAN.equals(beanName) || !(bean instanceof AuthenticationManager delegate)
                        || bean instanceof LoginProtectionAuthenticationManager) {
                    return bean;
                }
                return new LoginProtectionAuthenticationManager(delegate, loginIpPolicy, userMasterRepository, failureCounter,
                        environment.getProperty("egov.login.lock", Boolean.class, false),
                        environment.getProperty("egov.login.lockCount", Integer.class, 5),
                        environment.getProperty("egov.login.lockMinutes", Long.class, 30L));
            }
        };
    }

}
