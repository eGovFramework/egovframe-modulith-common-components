package egovframework.com.sec.gmt.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.sec.gmt.service.AuthorGroupInfoVO;
import egovframework.com.sec.gmt.service.EgovAuthorGroupInfoService;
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
import java.util.Map;

@Controller("gmtEgovAuthorGroupInfoController")
@RequestMapping("/sec/gmt")
@RequiredArgsConstructor
public class EgovAuthorGroupInfoController {

    private final EgovAuthorGroupInfoService service;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/authorGroupInfoListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String authorGroupInfoListView() {
        return "sec/gmt/authorGroupInfoList";
    }

    @PostMapping(value = "/authorGroupInfoDetailView")
    public String authorGroupInfoDetailView(AuthorGroupInfoVO authorGroupInfoVO, Model model) {
        model.addAttribute("authorGroupInfoVO", authorGroupInfoVO);
        return "sec/gmt/authorGroupInfoDetail";
    }

    @PostMapping(value = "/authorGroupInfoUpdateView")
    public String authorGroupInfoUpdateView(AuthorGroupInfoVO authorGroupInfoVO, Model model) {
        model.addAttribute("authorGroupInfoVO", authorGroupInfoVO);
        return "sec/gmt/authorGroupInfoUpdate";
    }

    @PostMapping(value = "/authorGroupInfoInsertView")
    public String authorGroupInfoInsertView(AuthorGroupInfoVO authorGroupInfoVO, Model model) {
        model.addAttribute("authorGroupInfoVO", authorGroupInfoVO);
        return "sec/gmt/authorGroupInfoInsert";
    }

    @PostMapping(value = "/authorGroupInfoList")
    public ResponseEntity<?> authorGroupInfoList(@ModelAttribute AuthorGroupInfoVO authorGroupInfoVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(authorGroupInfoVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        authorGroupInfoVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        authorGroupInfoVO.setLastIndex(paginationInfo.getLastRecordIndex());
        authorGroupInfoVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<AuthorGroupInfoVO> list = service.list(authorGroupInfoVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("authorGroupInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/authorGroupInfoDetail")
    public ResponseEntity<?> authorGroupInfoDetail(@ModelAttribute AuthorGroupInfoVO authorGroupInfoVO) {
        AuthorGroupInfoVO result = service.detail(authorGroupInfoVO);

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

    @PostMapping(value = "/authorGroupInfoInsert")
    public ResponseEntity<?> authorGroupInfoInsert(@Valid @ModelAttribute AuthorGroupInfoVO authorGroupInfoVO, BindingResult bindingResult) {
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

        AuthorGroupInfoVO result = service.insert(authorGroupInfoVO);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/authorGroupInfoUpdate")
    public ResponseEntity<?> authorGroupInfoUpdate(@Valid @ModelAttribute AuthorGroupInfoVO authorGroupInfoVO, BindingResult bindingResult) {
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

        AuthorGroupInfoVO result = service.update(authorGroupInfoVO);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/authorGroupInfoDelete")
    public ResponseEntity<?> authorGroupInfoDelete(@ModelAttribute AuthorGroupInfoVO authorGroupInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(authorGroupInfoVO, userInfo);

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
