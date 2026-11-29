package egovframework.com.uss.olp.qri.web;

import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.uss.olp.qri.service.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.Map;

/**
 * 설문관리·설문문항 화면의 응답결과 통계 팝업.
 * 통계는 응답결과 모듈이 소유하므로 기존 URL(/uss/olp/qmc, /uss/olp/qqm)과 응답 형식은 유지한 채 이 모듈에서 제공한다.
 */
@Controller("qriEgovQustnrRspnsResultStatsAPIController")
@RequiredArgsConstructor
public class EgovQustnrRspnsResultStatsAPIController {

    private final EgovQustnrRspnsResultService service;
    private final EgovQestnrInfoService qestnrInfoService;
    private final EgovQustnrQesitmService qustnrQesitmService;
    private final EgovQustnrIemService qustnrIemService;
    private final LoginUserContextResolver loginUserContextResolver;

    @PostMapping("/uss/olp/qmc/qustnrRspnsResultStats")
    public ResponseEntity<?> qestnrInfoStats(@RequestBody QustnrRspnsResultVO qustnrRspnsResultVO, HttpServletRequest request) {
        QestnrInfoDTO qestnrInfo = qestnrInfoService.detail(qustnrRspnsResultVO);
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);

        Map<String, Object> response = new HashMap<>();
        response.put("qestnrInfo", qestnrInfo);
        response.put("qustnrQesitmList", qustnrQesitmService.qustnrQesitmSummaryList(qustnrRspnsResultVO));
        response.put("qustnrIemList", qustnrIemService.qustnrIemList(qustnrRspnsResultVO));
        response.put("qustnrRspnsResultMCStats", service.qustnrRspnsResultMCStats(qustnrRspnsResultVO, userInfo));
        response.put("qustnrRspnsResultESStats", service.qustnrRspnsResultESStats(qustnrRspnsResultVO, userInfo));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/uss/olp/qqm/qustnrRspnsResultStats")
    public ResponseEntity<?> qustnrQesitmStats(@RequestBody QustnrRspnsResultVO qustnrRspnsResultVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QestnrInfoSummaryDTO qestnrInfo = qestnrInfoService.summary(qustnrRspnsResultVO);

        Map<String, Object> response = new HashMap<>();
        response.put("qestnrInfo", qestnrInfo);
        response.put("qustnrQesitmList", qustnrQesitmService.qustnrQesitmSummaryList(qustnrRspnsResultVO));
        response.put("qustnrIemList", qustnrIemService.qustnrIemSummaryList(qustnrRspnsResultVO));
        response.put("qustnrRspnsResultMCStats", service.qustnrRspnsResultMCStats(qustnrRspnsResultVO, userInfo));
        response.put("qustnrRspnsResultESStats", service.qustnrRspnsResultESStats(qustnrRspnsResultVO, userInfo));

        return ResponseEntity.ok(response);
    }

}
