package egovframework.com.sec.rmt.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.sec.rmt.service.EgovRoleInfoService;
import egovframework.com.sec.rmt.service.RoleInfoDTO;
import egovframework.com.sec.rmt.service.RoleInfoVO;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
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

@Controller("rmtEgovRoleManageController")
@RequestMapping("/sec/rmt")
@RequiredArgsConstructor
public class EgovRoleInfoController {

    private final EgovRoleInfoService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/roleInfoListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String roleInfoListView() {
        return "sec/rmt/roleInfoList";
    }

    @PostMapping(value = "/roleInfoDetailView")
    public String roleInfoDetailView(RoleInfoVO roleInfoVO, Model model) {
        model.addAttribute("roleInfoVO", roleInfoVO);
        return "sec/rmt/roleInfoDetail";
    }

    @PostMapping(value = "/roleInfoUpdateView")
    public String roleInfoUpdateView(RoleInfoVO roleInfoVO, Model model) {
        model.addAttribute("roleInfoVO", roleInfoVO);
        return "sec/rmt/roleInfoUpdate";
    }

    @PostMapping(value = "/roleInfoInsertView")
    public String roleInfoInsertView(RoleInfoVO roleInfoVO, Model model) {
        model.addAttribute("roleInfoVO", roleInfoVO);
        return "sec/rmt/roleInfoInsert";
    }

    @PostMapping(value = "/roleInfoList")
    public ResponseEntity<?> roleInfoList(@ModelAttribute RoleInfoVO roleInfoVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(roleInfoVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        roleInfoVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        roleInfoVO.setLastIndex(paginationInfo.getLastRecordIndex());
        roleInfoVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<RoleInfoDTO> list = service.list(roleInfoVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("roleInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/roleInfoDetail")
    public ResponseEntity<?> roleInfoDetail(@ModelAttribute RoleInfoVO roleInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        RoleInfoVO result = service.detail(roleInfoVO, userInfo);
        List<CmmnDetailCodeItem> list = cmmnDetailCodeService.list("COM029");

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

    @PostMapping(value = "/roleInfoInsert")
    public ResponseEntity<?> roleInfoInsert(@Valid @ModelAttribute RoleInfoVO roleInfoVO, BindingResult bindingResult, HttpServletRequest request) {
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
        RoleInfoVO result = service.insert(roleInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/roleInfoUpdate")
    public ResponseEntity<?> roleInfoUpdate(@Valid @ModelAttribute RoleInfoVO roleInfoVO, BindingResult bindingResult, HttpServletRequest request) {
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
        RoleInfoVO result = service.update(roleInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/roleInfoDelete")
    public ResponseEntity<?> roleInfoDelete(@ModelAttribute RoleInfoVO roleInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        service.delete(roleInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

}
