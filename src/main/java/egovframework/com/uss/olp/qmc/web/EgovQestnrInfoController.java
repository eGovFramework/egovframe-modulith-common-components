package egovframework.com.uss.olp.qmc.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uss.olp.qmc.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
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

@Controller("qmcEgovQestnrInfoController")
@RequestMapping("/uss/olp/qmc")
@RequiredArgsConstructor
public class EgovQestnrInfoController {

    private final EgovQestnrInfoService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final EgovQustnrTmplatService qustnrTmplatService;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/qestnrInfoListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String qestnrInfoListView(QestnrInfoVO qestnrInfoVO, Model model) {
        model.addAttribute("qestnrInfoVO", qestnrInfoVO);
        return "uss/olp/qmc/qestnrInfoList";
    }

    @PostMapping(value = "/qestnrInfoDetailView")
    public String qestnrInfoDetailView(QestnrInfoVO qestnrInfoVO, Model model) {
        model.addAttribute("qestnrInfoVO", qestnrInfoVO);
        return "uss/olp/qmc/qestnrInfoDetail";
    }

    @PostMapping(value = "/qestnrInfoInsertView")
    public String qestnrInfoInsertView(QestnrInfoVO qestnrInfoVO, Model model) {
        model.addAttribute("qestnrInfoVO", qestnrInfoVO);
        return "uss/olp/qmc/qestnrInfoInsert";
    }

    @PostMapping(value = "/qestnrInfoUpdateView")
    @OwnerCheck("qestnrInfo")
    public String qestnrInfoUpdateView(QestnrInfoVO qestnrInfoVO, Model model) {
        model.addAttribute("qestnrInfoVO", qestnrInfoVO);
        return "uss/olp/qmc/qestnrInfoUpdate";
    }

    @PostMapping("/qestnrInfoList")
    public ResponseEntity<?> qestnrInfoList(@ModelAttribute QestnrInfoVO qestnrInfoVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qestnrInfoVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qestnrInfoVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qestnrInfoVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qestnrInfoVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QestnrInfoDTO> list = service.list(qestnrInfoVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qestnrInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qestnrInfoDetail")
    public ResponseEntity<?> qestnrInfoDetail(@ModelAttribute QestnrInfoVO qestnrInfoVO) {
        QestnrInfoDTO result = service.detail(qestnrInfoVO);
        List<CmmnDetailCodeItem> cmmnDetailCodeList = cmmnDetailCodeService.list("COM034");
        List<QustnrTmplatVO> qustnrTmplatList = qustnrTmplatService.list();

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            response.put("cmmnDetailCodeList", cmmnDetailCodeList);
            response.put("qustnrTmplatList", qustnrTmplatList);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qestnrInfoInsert")
    public ResponseEntity<?> qestnrInfoInsert(@Valid @ModelAttribute QestnrInfoVO qestnrInfoVO, BindingResult bindingResult, HttpServletRequest request) {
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
        QestnrInfoVO result = service.insert(qestnrInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qestnrInfoUpdate")
    @OwnerCheck("qestnrInfo")
    public ResponseEntity<?> qestnrInfoUpdate(@Valid @ModelAttribute QestnrInfoVO qestnrInfoVO, BindingResult bindingResult, HttpServletRequest request) {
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
        QestnrInfoVO result = service.update(qestnrInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qestnrInfoDelete")
    @OwnerCheck("qestnrInfo")
    public ResponseEntity<?> qestnrInfoDelete(@ModelAttribute QestnrInfoVO qestnrInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(qestnrInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

}
