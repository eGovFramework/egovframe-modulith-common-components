package egovframework.com.cop.brd.service;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 게시기간(ntceBgnde, ntceEndde) 검사.
 * 값이 있으면 yyyy-MM-dd 형식의 실제 날짜여야 하고, 시작일은 종료일보다 늦을 수 없다.
 * 오류는 해당 필드(ntceBgnde, ntceEndde) 오류로 보고한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NtcePeriodValidator.class)
public @interface ValidNtcePeriod {

    String message() default "{comCopBbs.articleVO.ntceDeFormatError}";

    String orderMessage() default "{comCopBbs.articleVO.ntceDeError}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
