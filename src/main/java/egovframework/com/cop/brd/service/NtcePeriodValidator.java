package egovframework.com.cop.brd.service;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * {@link ValidNtcePeriod} 검사기
 */
public class NtcePeriodValidator implements ConstraintValidator<ValidNtcePeriod, BbsVO> {

    // 존재하지 않는 날짜(2026-02-30 등)도 거부하도록 STRICT 로 해석
    private static final DateTimeFormatter NTCE_DE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private String formatMessage;
    private String orderMessage;

    @Override
    public void initialize(ValidNtcePeriod annotation) {
        this.formatMessage = annotation.message();
        this.orderMessage = annotation.orderMessage();
    }

    @Override
    public boolean isValid(BbsVO bbsVO, ConstraintValidatorContext context) {
        if (bbsVO == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        LocalDate bgnde = null;
        LocalDate endde = null;
        if (StringUtils.isNotBlank(bbsVO.getNtceBgnde())) {
            bgnde = parse(bbsVO.getNtceBgnde());
            if (bgnde == null) {
                addViolation(context, formatMessage, "ntceBgnde");
                valid = false;
            }
        }
        if (StringUtils.isNotBlank(bbsVO.getNtceEndde())) {
            endde = parse(bbsVO.getNtceEndde());
            if (endde == null) {
                addViolation(context, formatMessage, "ntceEndde");
                valid = false;
            }
        }

        if (bgnde != null && endde != null && bgnde.isAfter(endde)) {
            addViolation(context, orderMessage, "ntceEndde");
            valid = false;
        }

        return valid;
    }

    private static LocalDate parse(String value) {
        try {
            return LocalDate.parse(value.trim(), NTCE_DE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static void addViolation(ConstraintValidatorContext context, String message, String field) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }

}
