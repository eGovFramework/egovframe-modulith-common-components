package egovframework.com.uss;

import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 설문 화면 공통코드 조회 (설문대상 COM034, 질문유형 COM018, 성별 COM014, 직업유형 COM034)
 */
@Controller("ussEgovQuestionnaireCodeAPIController")
@RequiredArgsConstructor
public class EgovQuestionnaireCodeAPIController {

    private final EgovCmmnDetailCodeLookupService service;

    /**
     * 설문관리: 설문대상
     */
    @PostMapping("/uss/olp/qmc/cmmnDetailCodeList")
    public ResponseEntity<?> qestnrInfoCodeList() {
        return ResponseEntity.ok(codes("cmmnDetailCodeList", "COM034"));
    }

    /**
     * 설문문항: 질문유형
     */
    @PostMapping("/uss/olp/qqm/cmmnDetailCodeList")
    public ResponseEntity<?> qustnrQesitmCodeList() {
        return ResponseEntity.ok(codes("cmmnDetailCodeList", "COM018"));
    }

    /**
     * 응답결과, 설문응답자: 성별, 직업유형
     */
    @PostMapping({"/uss/olp/qri/cmmnDetailCodeList", "/uss/olp/qrm/cmmnDetailCodeList"})
    public ResponseEntity<?> respondCodeList() {
        Map<String, Object> response = codes("sexdstnList", "COM014");
        response.putAll(codes("occpTyList", "COM034"));
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> codes(String key, String codeId) {
        List<CmmnDetailCodeItem> list = service.list(codeId);
        Map<String, Object> response = new HashMap<>();
        response.put(key, list);
        return response;
    }

}
