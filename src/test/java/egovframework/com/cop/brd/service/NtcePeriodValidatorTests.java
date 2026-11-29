package egovframework.com.cop.brd.service;

import egovframework.com.cmm.config.TrimmedCharConverter;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 게시기간 검사 : yyyy-MM-dd 형식의 실제 날짜, 시작일 <= 종료일. 오류는 해당 필드로 보고한다.
 */
class NtcePeriodValidatorTests {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private static BbsVO article(String bgnde, String endde) {
        BbsVO vo = new BbsVO();
        vo.setNttSj("제목");
        vo.setNttCn("내용");
        vo.setNtceBgnde(bgnde);
        vo.setNtceEndde(endde);
        return vo;
    }

    private static Set<String> invalidFields(BbsVO vo) {
        return validator.validate(vo).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void acceptsValidOrEmptyPeriod() {
        assertThat(invalidFields(article("2026-11-01", "2099-12-31"))).isEmpty();
        assertThat(invalidFields(article("2026-11-01", "2026-11-01"))).isEmpty();
        // 화면의 미입력 기본값
        assertThat(invalidFields(article("1900-01-01", "9999-12-31"))).isEmpty();
        assertThat(invalidFields(article(null, null))).isEmpty();
        assertThat(invalidFields(article("", " "))).isEmpty();
        assertThat(invalidFields(article("2026-11-01", null))).isEmpty();
    }

    @Test
    void rejectsInvalidFormatOnEachField() {
        assertThat(invalidFields(article("abc", "2099-12-31"))).containsExactly("ntceBgnde");
        assertThat(invalidFields(article("2026-11-01", "20991231"))).containsExactly("ntceEndde");
        assertThat(invalidFields(article("2026/11/01", "2026-1-1"))).containsExactlyInAnyOrder("ntceBgnde", "ntceEndde");
        // 존재하지 않는 날짜
        assertThat(invalidFields(article("2026-02-30", null))).containsExactly("ntceBgnde");
        assertThat(invalidFields(article("2026-13-01", null))).containsExactly("ntceBgnde");
    }

    @Test
    void rejectsStartAfterEnd() {
        Set<ConstraintViolation<BbsVO>> violations = validator.validate(article("2026-12-01", "2026-11-01"));

        assertThat(violations).hasSize(1);
        ConstraintViolation<BbsVO> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath()).hasToString("ntceEndde");
        assertThat(violation.getMessageTemplate()).isEqualTo("{comCopBbs.articleVO.ntceDeError}");
    }

    @Test
    void converterTrimsCharPadding() {
        TrimmedCharConverter converter = new TrimmedCharConverter();

        assertThat(converter.convertToEntityAttribute("2026-11-01          ")).isEqualTo("2026-11-01");
        assertThat(converter.convertToEntityAttribute("                    ")).isNull();
        assertThat(converter.convertToDatabaseColumn("")).isNull();
        assertThat(converter.convertToDatabaseColumn(" 2026-11-01 ")).isEqualTo("2026-11-01");
    }

}
