package egovframework.com.uss.olp;

import egovframework.com.uss.olp.qri.service.EgovQustnrRspnsResultService;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultMCStatsDTO;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 객관식 통계 조회. 항목별 응답 수와 비율이 시드 데이터 기준으로 계산된다.
 * 내장 HSQLDB 기본값 데이터(응답결과 19, 설문항목 7)를 사용한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class QustnrMCStatsTests {

    private static final String TMPLAT_ID = "QTMPLA_0000000000001";
    private static final String QESTNR_ID = "QMANAGE_000000000001";

    @Autowired
    EgovQustnrRspnsResultService qustnrRspnsResultService;

    @Test
    void mcStatsCountsAndPercentMatchSeedData() {
        // 문항1: 응답 5건 (항목1 1건, 항목2 1건, 항목3 3건)
        // 문항2: 응답 9건 (항목4 3건, 항목5 2건, 항목6 2건, 항목7 2건)
        QustnrRspnsResultVO vo = new QustnrRspnsResultVO();
        vo.setQustnrTmplatId(TMPLAT_ID);
        vo.setQestnrId(QESTNR_ID);

        List<QustnrRspnsResultMCStatsDTO> stats = qustnrRspnsResultService.qustnrRspnsResultMCStats(
                vo, Map.of("uniqId", "USRCNFRM_00000000001"));

        assertThat(stats).isNotEmpty();

        // 문항1 항목3("5.x버전"): 3건 / 5건 = 60%
        assertThat(stats).anySatisfy(stat -> {
            assertThat(stat.getQustnrIemId()).isEqualTo("QESITM_0000000000003");
            assertThat(stat.getIemCn()).isEqualTo("5.x버전");
            assertThat(stat.getQustnrIemIdCount()).isEqualTo(3);
            assertThat(stat.getQustnrIemIdPercent()).isEqualTo(60);
        });

        // 문항2 항목5("실행환경"): 2건 / 9건 = 22%
        assertThat(stats).anySatisfy(stat -> {
            assertThat(stat.getQustnrIemId()).isEqualTo("QESITM_0000000000005");
            assertThat(stat.getQustnrIemIdCount()).isEqualTo(2);
            assertThat(stat.getQustnrIemIdPercent()).isEqualTo(22);
        });
    }

    @Test
    void mcStatsRejectsUnauthenticatedCaller() {
        QustnrRspnsResultVO vo = new QustnrRspnsResultVO();
        vo.setQustnrTmplatId(TMPLAT_ID);
        vo.setQestnrId(QESTNR_ID);

        assertThatThrownBy(() -> qustnrRspnsResultService.qustnrRspnsResultMCStats(vo, Map.of()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("인증 정보가 없습니다.");
    }
}
