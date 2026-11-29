package egovframework.com.cmm.security.ownership;

import java.lang.annotation.*;

/**
 * 등록자만 호출할 수 있는 메서드 표시 (수정 화면·수정·삭제).
 * {@link EgovOwnershipSecurityConfig} 의 Pointcut 이 이 애너테이션을 대상으로 소유권을 확인한다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OwnerCheck {

    /**
     * 소유권 확인 대상 리소스 ({@link OwnershipResolver#resource()})
     */
    String value();

}
