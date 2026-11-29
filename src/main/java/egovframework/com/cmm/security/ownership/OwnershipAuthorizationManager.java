package egovframework.com.cmm.security.ownership;

import org.aopalliance.intercept.MethodInvocation;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;

import java.beans.PropertyDescriptor;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@link OwnerCheck} 메서드의 VO 인자로 대상 리소스를 찾아 로그인 사용자가 등록자인지 판단한다.
 */
public class OwnershipAuthorizationManager implements AuthorizationManager<MethodInvocation> {

    private final Supplier<OwnershipVerifier> ownershipVerifier;

    public OwnershipAuthorizationManager(Supplier<OwnershipVerifier> ownershipVerifier) {
        this.ownershipVerifier = ownershipVerifier;
    }

    /**
     * 컨트롤러 인자 중 VO(egovframework 패키지 클래스)의 값 필드를 키로 사용한다.
     */
    private static Map<String, Object> keys(Object[] arguments) {
        Map<String, Object> keys = new HashMap<>();
        for (Object argument : arguments) {
            if (argument == null || !argument.getClass().getName().startsWith("egovframework.")) {
                continue;
            }
            BeanWrapper wrapper = new BeanWrapperImpl(argument);
            for (PropertyDescriptor descriptor : wrapper.getPropertyDescriptors()) {
                Class<?> type = descriptor.getPropertyType();
                if (wrapper.isReadableProperty(descriptor.getName()) && type != null
                        && (CharSequence.class.isAssignableFrom(type) || Number.class.isAssignableFrom(type)
                        || type.isPrimitive())) {
                    keys.putIfAbsent(descriptor.getName(), wrapper.getPropertyValue(descriptor.getName()));
                }
            }
        }
        return keys;
    }

    @Override
    public AuthorizationResult authorize(Supplier<Authentication> authentication, MethodInvocation invocation) {
        OwnerCheck ownerCheck = AnnotatedElementUtils.findMergedAnnotation(invocation.getMethod(), OwnerCheck.class);
        if (ownerCheck == null) {
            // Pointcut 을 실행 메서드 패턴(execution)으로 바꾼 경우 애너테이션이 없는 메서드는 판단하지 않음
            return new AuthorizationDecision(true);
        }
        Map<String, Object> keys = keys(invocation.getArguments());
        Optional<String> deniedMessageCode = ownershipVerifier.get()
                .findDeniedMessageCode(ownerCheck.value(), keys, authentication.get());
        return new OwnershipDecision(deniedMessageCode.isEmpty(), deniedMessageCode.orElse(null));
    }

    @Override
    @Deprecated
    public AuthorizationDecision check(Supplier<Authentication> authentication, MethodInvocation invocation) {
        return (AuthorizationDecision) authorize(authentication, invocation);
    }

    /**
     * 소유권 확인 결과. 예외 처리에서 일반 권한 거부와 구분하고 거부 사유(안내메시지 코드)를 전달한다.
     */
    public static class OwnershipDecision extends AuthorizationDecision {

        private final String messageCode;

        public OwnershipDecision(boolean granted, String messageCode) {
            super(granted);
            this.messageCode = messageCode;
        }

        public String getMessageCode() {
            return messageCode != null ? messageCode : OwnershipVerifier.NOT_OWNER_MESSAGE_CODE;
        }

    }

}
