package egovframework.com.uss.olp.qqm.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uss.olp.qqm.service.EgovQustnrQesitmService;
import egovframework.com.uss.olp.qqm.service.QustnrQesitmDTO;
import egovframework.com.uss.olp.qqm.service.QustnrQesitmVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("qqmEgovQustnrQesitmController")
@RequestMapping("/uss/olp/qqm")
@RequiredArgsConstructor
public class EgovQustnrQesitmController {

    private final EgovQustnrQesitmService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final MessageSource messageSource;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/qustnrQesitmListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String qustnrQesitmListView(QustnrQesitmVO qustnrQesitmVO, Model model) {
        model.addAttribute("qustnrQesitmVO", qustnrQesitmVO);
        return "uss/olp/qqm/qustnrQesitmList";
    }

    @PostMapping(value = "/qustnrQesitmDetailView")
    public String qustnrQesitmDetailView(QustnrQesitmVO qustnrQesitmVO, Model model) {
        model.addAttribute("qustnrQesitmVO", qustnrQesitmVO);
        return "uss/olp/qqm/qustnrQesitmDetail";
    }

    @PostMapping(value = "/qustnrQesitmInsertView")
    public String qustnrQesitmInsertView(QustnrQesitmVO qustnrQesitmVO, Model model) {
        model.addAttribute("qustnrQesitmVO", qustnrQesitmVO);
        return "uss/olp/qqm/qustnrQesitmInsert";
    }

    @PostMapping(value = "/qustnrQesitmUpdateView")
    @OwnerCheck("qustnrQesitm")
    public String qustnrQesitmUpdateView(QustnrQesitmVO qustnrQesitmVO, Model model) {
        model.addAttribute("qustnrQesitmVO", qustnrQesitmVO);
        return "uss/olp/qqm/qustnrQesitmUpdate";
    }

    @PostMapping("/qustnrQesitmList")
    public ResponseEntity<?> qustnrQesitmList(@ModelAttribute QustnrQesitmVO qustnrQesitmVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qustnrQesitmVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qustnrQesitmVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qustnrQesitmVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qustnrQesitmVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QustnrQesitmDTO> list = service.list(qustnrQesitmVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qustnrQesitmList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrQesitmDetail")
    public ResponseEntity<?> qustnrQesitmDetail(@ModelAttribute QustnrQesitmVO qustnrQesitmVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QustnrQesitmDTO result = service.detail(qustnrQesitmVO, userInfo);
        List<CmmnDetailCodeItem> cmmnDetailCodeList = cmmnDetailCodeService.list("COM018");

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            response.put("cmmnDetailCodeList", cmmnDetailCodeList);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 등록 화면에서 설문 선택 시 시작된 설문인지 확인. 시작된 설문이면 안내메시지를 돌려준다.
     */
    @PostMapping("/qestnrStartedCheck")
    public ResponseEntity<?> qestnrStartedCheck(@ModelAttribute QustnrQesitmVO qustnrQesitmVO) {
        boolean started = service.isQestnrStarted(qustnrQesitmVO.getQustnrTmplatId(), qustnrQesitmVO.getQestnrId());
        Map<String, Object> response = new HashMap<>();
        response.put("started", started);
        if (started) {
            response.put("message", startedMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrQesitmInsert")
    public ResponseEntity<?> qustnrQesitmInsert(@Valid @ModelAttribute QustnrQesitmVO qustnrQesitmVO, BindingResult bindingResult, HttpServletRequest request) {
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

        if (service.isQestnrStarted(qustnrQesitmVO.getQustnrTmplatId(), qustnrQesitmVO.getQestnrId())) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "started");
            response.put("message", startedMessage());
            return ResponseEntity.ok(response);
        }

        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QustnrQesitmVO result = service.insert(qustnrQesitmVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrQesitmUpdate")
    @OwnerCheck("qustnrQesitm")
    public ResponseEntity<?> qustnrQesitmUpdate(@Valid @ModelAttribute QustnrQesitmVO qustnrQesitmVO, BindingResult bindingResult, HttpServletRequest request) {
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
        QustnrQesitmVO result = service.update(qustnrQesitmVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrQesitmDelete")
    @OwnerCheck("qustnrQesitm")
    public ResponseEntity<?> qustnrQesitmDelete(@ModelAttribute QustnrQesitmVO qustnrQesitmVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(qustnrQesitmVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    private String startedMessage() {
        return messageSource.getMessage("fail.qustnrStarted.msg", null, LocaleContextHolder.getLocale());
    }

}
