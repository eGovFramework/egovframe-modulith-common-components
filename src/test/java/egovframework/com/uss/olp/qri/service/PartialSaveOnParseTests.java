package egovframework.com.uss.olp.qri.service;

import egovframework.com.uss.olp.qri.service.impl.EgovQustnrRspnsResultServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 설문 응답 등록의 항목 파싱 검증.
 * 잘못된 형식의 항목(쉼표 1개)이면 ArrayIndexOutOfBoundsException이
 * 발생해 false를 반환하고 부분 저장이 없어야 한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class PartialSaveOnParseTests {

    @Autowired
    EgovQustnrRspnsResultServiceImpl service;

    @Test
    void malformedItemReturnsFalseInsteadOfThrowing() {
        QustnrRspnsResultVO vo = new QustnrRspnsResultVO();
        vo.setQustnrTmplatId("QTMPLA_0000000000001");
        vo.setQestnrId("QMANAGE_000000000001");
        vo.setQustnrItemList(new String[]{"1,QSTN_000000000001"}); // 쉼표 1개 — itemList[2] 접근 시 예외

        boolean result = service.insert(vo, Map.of("uniqId", "TEST1"));

        assertThat(result).isFalse();
    }
}