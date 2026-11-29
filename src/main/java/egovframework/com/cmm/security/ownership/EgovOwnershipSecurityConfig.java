package egovframework.com.cmm.security.ownership;

import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.security.authorization.method.AuthorizationInterceptorsOrder;
import org.springframework.security.authorization.method.AuthorizationManagerBeforeMethodInterceptor;

/**
 * 소유권 확인 (Spring Security 메서드 인가).
 * <p>
 * Advisor 는 인프라 빈으로 먼저 생성되므로 검증기(리포지토리 의존)는 호출 시점에 조회한다.
 * Pointcut 에 해당하는 메서드는 실행 전에 {@link OwnershipAuthorizationManager} 가 등록자 여부를 판단하고,
 * 등록자가 아니면 {@link org.springframework.security.authorization.AuthorizationDeniedException} 이 발생한다.
 * 기본 Pointcut 은 {@link OwnerCheck} 애너테이션이며 egov.security.ownership.pointcut 으로 바꿀 수 있다.
 * (예: execution(* egovframework.com..web.*.*Delete(..)) — 애너테이션이 없는 메서드는 리소스를 알 수 없어 통과)
 */
@Configuration(proxyBeanMethods = false)
public class EgovOwnershipSecurityConfig {

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    static Advisor ownershipAuthorizationAdvisor(
            @Value("${egov.security.ownership.pointcut:@annotation(egovframework.com.cmm.security.ownership.OwnerCheck)}")
            String expression,
            ObjectProvider<OwnershipVerifier> ownershipVerifier) {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression(expression);

        AuthorizationManagerBeforeMethodInterceptor interceptor = new AuthorizationManagerBeforeMethodInterceptor(
                pointcut, new OwnershipAuthorizationManager(ownershipVerifier::getObject));
        interceptor.setOrder(AuthorizationInterceptorsOrder.PRE_AUTHORIZE.getOrder());
        return interceptor;
    }

}
