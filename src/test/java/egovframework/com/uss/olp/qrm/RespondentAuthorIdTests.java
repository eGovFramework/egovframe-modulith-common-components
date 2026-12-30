package egovframework.com.uss.olp.qrm;

import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfo;
import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfoId;
import egovframework.com.uss.olp.qrm.repository.EgovQustnrRespondInfoRepository;
import egovframework.com.uss.olp.qrm.service.EgovQustnrRespondInfoService;
import egovframework.com.uss.olp.qrm.service.QustnrRespondInfoVO;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 응답자 등록 시 등록자가 서비스 계층에서 설정되는지 검증한다.
 * 컨트롤러가 아니라 서비스에서 설정하므로, 서비스 직접 호출 시에도 등록자가 저장된다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class RespondentAuthorIdTests {

    @Autowired
    EgovQustnrRespondInfoService qustnrRespondInfoService;

    @Autowired
    EgovQustnrRespondInfoRepository repository;

    @Autowired
    EntityManager entityManager;

    private static final Map<String, String> USER_INFO = Map.of("uniqId", "USRCNFRM_99999999999");

    @Test
    void insertSetsAuthorIdFromServiceLayer() {
        QustnrRespondInfoVO vo = new QustnrRespondInfoVO();
        vo.setQustnrTmplatId("TMPL_TEST_001");
        vo.setQestnrId("QESTN_TEST_001");
        vo.setRespondNm("테스트 응답자");
        vo.setSexdstnCode("M");
        vo.setOccpTyCode("1");

        QustnrRespondInfoVO result = qustnrRespondInfoService.insert(vo, USER_INFO);

        assertThat(result).isNotNull();
        assertThat(result.getQustnrRespondId()).startsWith("QRPD_");
        assertThat(result.getFrstRegisterId()).isEqualTo("USRCNFRM_99999999999");
        assertThat(result.getLastUpdusrId()).isEqualTo("USRCNFRM_99999999999");
    }
}