package egovframework.com.sec.ram.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.sec.ram.service.AuthorInfoVO;
import egovframework.com.sec.ram.service.EgovAuthorManageService;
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

@Controller("ramEgovAuthorInfoController")
@RequestMapping("/sec/ram")
@RequiredArgsConstructor
public class EgovAuthorInfoController {

    private final EgovAuthorManageService service;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/authorInfoListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String authorInfoListView(AuthorInfoVO authorInfoVO, Model model) {
        model.addAttribute("authorInfoVO", authorInfoVO);
        return "sec/ram/authorInfoList";
    }

    @PostMapping(value = "/authorInfoDetailView")
    public String authorInfoDetailView(AuthorInfoVO authorInfoVO, Model model) {
        model.addAttribute("authorInfoVO", authorInfoVO);
        return "sec/ram/authorInfoDetail";
    }

    @PostMapping(value = "/authorInfoUpdateView")
    public String authorInfoUpdateView(AuthorInfoVO authorInfoVO, Model model) {
        model.addAttribute("authorInfoVO", authorInfoVO);
        return "sec/ram/authorInfoUpdate";
    }

    @PostMapping(value = "/authorInfoInsertView")
    public String authorInfoInsertView(AuthorInfoVO authorInfoVO, Model model) {
        model.addAttribute("authorInfoVO", authorInfoVO);
        return "sec/ram/authorInfoInsert";
    }

    @PostMapping(value = "/authorRoleInfoListView")
    public String authorRoleInfoListView(AuthorInfoVO authorInfoVO, Model model) {
        model.addAttribute("authorInfoVO", authorInfoVO);
        return "sec/ram/roleInfoList";
    }

    @PostMapping(value = "/authorInfoList")
    public ResponseEntity<?> authorInfoList(@ModelAttribute AuthorInfoVO authorInfoVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(authorInfoVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        authorInfoVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        authorInfoVO.setLastIndex(paginationInfo.getLastRecordIndex());
        authorInfoVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<AuthorInfoVO> list = service.list(authorInfoVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("authorInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/authorInfoDetail")
    public ResponseEntity<?> authorInfoDetail(@ModelAttribute AuthorInfoVO authorInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        AuthorInfoVO result = service.detail(authorInfoVO, userInfo);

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

    @PostMapping(value = "/authorInfoInsert")
    public ResponseEntity<?> authorInfoInsert(@Valid @ModelAttribute AuthorInfoVO authorInfoVO, BindingResult bindingResult, HttpServletRequest request) {
        // 이미 사용 중인 키로 등록하면 기존 데이터가 덮어써지므로 입력 오류로 처리
        if (!bindingResult.hasFieldErrors("authorCode") && service.exists(authorInfoVO)) {
            bindingResult.rejectValue("authorCode", "duplicate", "이미 사용 중인 권한코드입니다.");
        }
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
        AuthorInfoVO result = service.insert(authorInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/authorInfoUpdate")
    public ResponseEntity<?> authorInfoUpdate(@Valid @ModelAttribute AuthorInfoVO authorInfoVO, BindingResult bindingResult, HttpServletRequest request) {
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
        AuthorInfoVO result = service.update(authorInfoVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/authorInfoDelete")
    public ResponseEntity<?> authorInfoDelete(@ModelAttribute AuthorInfoVO authorInfoVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(authorInfoVO, userInfo);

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
