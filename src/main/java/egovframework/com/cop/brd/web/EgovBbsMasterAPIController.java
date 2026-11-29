package egovframework.com.cop.brd.web;

import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterOptnVO;
import egovframework.com.cop.brd.service.BbsMasterOptnPublicVO;
import egovframework.com.cop.brd.service.BbsMasterVO;
import egovframework.com.cop.brd.service.EgovBbsMasterService;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("brdEgovBbsMasterAPIController")
@RequestMapping("/cop/brd")
@RequiredArgsConstructor
public class EgovBbsMasterAPIController {

    private final EgovBbsMasterService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final LoginUserContextResolver loginUserContextResolver;

    @PostMapping(value = "/bbsMasterDetail")
    public ResponseEntity<?> bbsMasterDetail(@ModelAttribute BbsMasterVO bbsMasterVO) {
        BbsMasterDTO result = service.detail(bbsMasterVO);
        List<CmmnDetailCodeItem> list = cmmnDetailCodeService.list("COM101");

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            response.put("cmmnDetailCodeList", list);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/selectBBSMasterOptn")
    public ResponseEntity<?> selectBBSMasterOptn(String bbsId, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        if (ObjectUtils.isEmpty(userInfo.get("uniqId"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        BbsMasterOptnVO bbsMasterOptnVO = service.selectBBSMasterOptn(bbsId);
        if (bbsMasterOptnVO == null) {
            return ResponseEntity.notFound().build();
        }
        if (!service.isBbsMasterOptnAccessible(bbsId, userInfo.get("uniqId"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(BbsMasterOptnPublicVO.from(bbsMasterOptnVO));
    }

}
