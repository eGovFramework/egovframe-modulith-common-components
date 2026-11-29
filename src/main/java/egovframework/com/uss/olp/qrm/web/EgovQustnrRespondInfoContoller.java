package egovframework.com.uss.olp.qrm.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uss.olp.qrm.service.EgovQustnrRespondInfoService;
import egovframework.com.uss.olp.qrm.service.QustnrRespondInfoDTO;
import egovframework.com.uss.olp.qrm.service.QustnrRespondInfoVO;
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

@Controller("qrmEgovQustnrRespondInfoContoller")
@RequestMapping("/uss/olp/qrm")
@RequiredArgsConstructor
public class EgovQustnrRespondInfoContoller {

    private final EgovQustnrRespondInfoService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/qustnrRespondInfoListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String qustnrRespondInfoListView(QustnrRespondInfoVO qustnrRespondInfoVO, Model model) {
        model.addAttribute("qustnrRespondInfoVO", qustnrRespondInfoVO);
        return "uss/olp/qrm/qustnrRespondInfoList";
    }

    @PostMapping(value = "/qustnrRespondInfoDetailView")
    public String qustnrRespondInfoDetailView(QustnrRespondInfoVO qustnrRespondInfoVO, Model model) {
        model.addAttribute("qustnrRespondInfoVO", qustnrRespondInfoVO);
        return "uss/olp/qrm/qustnrRespondInfoDetail";
    }

    @PostMapping(value = "/qustnrRespondInfoInsertView")
    public String qustnrRespondInfoInsertView(QustnrRespondInfoVO qustnrRespondInfoVO, Model model) {
        model.addAttribute("qustnrRespondInfoVO", qustnrRespondInfoVO);
        return "uss/olp/qrm/qustnrRespondInfoInsert";
    }

    @PostMapping(value = "/qustnrRespondInfoUpdateView")
    @OwnerCheck("qustnrRespondInfo")
    public String qustnrRespondInfoUpdateView(QustnrRespondInfoVO qustnrRespondInfoVO, Model model) {
        model.addAttribute("qustnrRespondInfoVO", qustnrRespondInfoVO);
        return "uss/olp/qrm/qustnrRespondInfoUpdate";
    }

    @PostMapping("/qustnrRespondInfoList")
    public ResponseEntity<?> qustnrRespondInfoList(@ModelAttribute QustnrRespondInfoVO qustnrRespondInfoVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qustnrRespondInfoVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qustnrRespondInfoVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qustnrRespondInfoVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qustnrRespondInfoVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QustnrRespondInfoDTO> list = service.list(qustnrRespondInfoVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qustnrRespondInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrRespondInfoDetail")
    public ResponseEntity<?> qustnrRespondInfoDetail(@ModelAttribute QustnrRespondInfoVO qustnrRespondInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QustnrRespondInfoDTO result = service.detail(qustnrRespondInfoVO, userInfo);
        List<CmmnDetailCodeItem> sexdstnList = cmmnDetailCodeService.list("COM014");
        List<CmmnDetailCodeItem> occpTyList = cmmnDetailCodeService.list("COM034");

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            response.put("sexdstnList", sexdstnList);
            response.put("occpTyList", occpTyList);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrRespondInfoInsert")
    public ResponseEntity<?> qustnrRespondInfoInsert(
            @Valid @ModelAttribute QustnrRespondInfoVO qustnrRespondInfoVO,
            BindingResult bindingResult,
            HttpServletRequest request
    ) {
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
        qustnrRespondInfoVO.setFrstRegisterId(userInfo.get("uniqId"));
        qustnrRespondInfoVO.setLastUpdusrId(userInfo.get("uniqId"));
        QustnrRespondInfoVO result = service.insert(qustnrRespondInfoVO);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrRespondInfoUpdate")
    @OwnerCheck("qustnrRespondInfo")
    public ResponseEntity<?> qustnrRespondInfoUpdate(
            @Valid @ModelAttribute QustnrRespondInfoVO qustnrRespondInfoVO,
            BindingResult bindingResult,
            HttpServletRequest request
    ) {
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
        QustnrRespondInfoVO result = service.update(qustnrRespondInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrRespondInfoDelete")
    @OwnerCheck("qustnrRespondInfo")
    public ResponseEntity<?> qustnrRespondInfoDelete(@ModelAttribute QustnrRespondInfoVO qustnrRespondInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(qustnrRespondInfoVO, userInfo);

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
