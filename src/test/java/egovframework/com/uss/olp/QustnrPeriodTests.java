package egovframework.com.uss.olp;

import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 설문기간(시작일~종료일, 양 끝 포함) 안에서만 설문조사에 응답할 수 있다.
 * 기본 설문지 기간: 2026-05-01 ~ 2026-05-31
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class QustnrPeriodTests {

    private static final String TMPLAT_ID = "QTMPLA_0000000000001";
    private static final String QESTNR_ID = "QMANAGE_000000000001";

    @Autowired
    QestnrInfoQueryApi qestnrInfoQueryApi;

    @Test
    void openWithinPeriodIncludingBounds() {
        assertThat(isOpen(LocalDate.of(2026, 5, 1))).isTrue();
        assertThat(isOpen(LocalDate.of(2026, 5, 15))).isTrue();
        assertThat(isOpen(LocalDate.of(2026, 5, 31))).isTrue();
    }

    @Test
    void closedOutsidePeriod() {
        assertThat(isOpen(LocalDate.of(2026, 4, 30))).isFalse();
        assertThat(isOpen(LocalDate.of(2026, 6, 1))).isFalse();
    }

    @Test
    void closedForUnknownQestnr() {
        assertThat(qestnrInfoQueryApi.isOpen(TMPLAT_ID, "QMANAGE_999999999999", LocalDate.of(2026, 5, 15))).isFalse();
    }

    private boolean isOpen(LocalDate date) {
        return qestnrInfoQueryApi.isOpen(TMPLAT_ID, QESTNR_ID, date);
    }

}
