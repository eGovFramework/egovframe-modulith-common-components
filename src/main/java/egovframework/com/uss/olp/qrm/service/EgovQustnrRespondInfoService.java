package egovframework.com.uss.olp.qrm.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovQustnrRespondInfoService {

    Page<QustnrRespondInfoDTO> list(QustnrRespondInfoVO qustnrRespondInfoVO);

    /**
     * 설문지의 응답자 목록 (설문관리 화면의 응답자 목록)
     */
    Page<QustnrRespondInfoDTO> listByQestnr(QustnrRespondInfoVO qustnrRespondInfoVO);

    QustnrRespondInfoDTO detail(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo);

    QustnrRespondInfoVO insert(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo);

    QustnrRespondInfoVO update(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo);

    boolean delete(QustnrRespondInfoVO qustnrRespondInfoVO, Map<String, String> userInfo);

}
