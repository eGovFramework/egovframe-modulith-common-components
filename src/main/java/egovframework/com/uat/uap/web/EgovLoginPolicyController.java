package egovframework.com.uat.uap.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.uat.uap.service.EgovLoginPolicyService;
import egovframework.com.uat.uap.service.LoginPolicyDTO;
import egovframework.com.uat.uap.service.LoginPolicyVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.HashMap;
import java.util.Map;

@Controller("uapEgovLoginPolicyController")
@RequestMapping("/uat/uap")
@RequiredArgsConstructor
public class EgovLoginPolicyController {

    private final EgovLoginPolicyService service;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;

    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/loginPolicyListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String loginPolicyListView(LoginPolicyVO loginPolicyVO, ModelMap model) {
        model.addAttribute("loginPolicyVO", loginPolicyVO);
        return "uat/uap/loginPolicyList";
    }

    @PostMapping(value = "/loginPolicyDetailView")
    public String loginPolicyDetailView(LoginPolicyVO loginPolicyVO, ModelMap model) {
        model.addAttribute("loginPolicyVO", loginPolicyVO);
        return "uat/uap/loginPolicyUpdate";
    }

    @PostMapping(value = "/loginPolicyList")
    public ResponseEntity<?> loginPolicyList(@ModelAttribute LoginPolicyVO loginPolicyVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);

        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(loginPolicyVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        loginPolicyVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        loginPolicyVO.setLastIndex(paginationInfo.getLastRecordIndex());
        loginPolicyVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<LoginPolicyDTO> list;
        try {
            list = service.list(loginPolicyVO, userInfo);
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("loginPolicyList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/loginPolicyDetail")
    public ResponseEntity<?> loginPolicyDetail(@ModelAttribute LoginPolicyVO loginPolicyVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);

        LoginPolicyVO result;
        try {
            result = service.detail(loginPolicyVO, userInfo);
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/loginPolicySave")
    public ResponseEntity<?> loginPolicySave(@Valid @ModelAttribute LoginPolicyVO loginPolicyVO, BindingResult bindingResult, HttpServletRequest request) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            Map<String, Object> response = new HashMap<>();
            response.put("status", "valid");
            response.put("errors", errors);
            return ResponseEntity.ok(response);
        }

        Map<String, String> userInfo = loginUserContextResolver.resolve(request);

        LoginPolicyVO result;
        try {
            result = service.save(loginPolicyVO, userInfo);
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/loginPolicyDelete")
    public ResponseEntity<?> loginPolicyDelete(@ModelAttribute LoginPolicyVO loginPolicyVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        try {
            service.delete(loginPolicyVO, userInfo);
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }
        return ResponseEntity.ok("success");
    }

    /**
     * 로그인정책 서비스에서 던지는 권한/인증 관련 {@link IllegalStateException}을 HTTP 상태·본문으로 변환한다.
     */
    private ResponseEntity<?> responseEntityForLoginPolicyException(IllegalStateException e) {
        String msg = e.getMessage();
        if ("인증 정보가 없습니다.".equals(msg)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg);
        }
        if (msg != null && msg.contains("찾을 수 없습니다")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg != null && msg.contains("권한")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(msg);
        }
        throw e;
    }

}
