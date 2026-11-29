package egovframework.com.cop.bls.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.cop.bls.service.BlogDTO;
import egovframework.com.cop.bls.service.BlogVO;
import egovframework.com.cop.bls.service.EgovBlogService;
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

@Controller("blsEgovBlogController")
@RequestMapping("/cop/bls")
@RequiredArgsConstructor
public class EgovBlogController {

    private final EgovBlogService service;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/blogListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String blogListView(BlogVO blogVO, Model model) {
        model.addAttribute("blogVO", blogVO);
        return "cop/bls/blogList";
    }

    @PostMapping(value = "/blogDetailView")
    public String blogDetailView(BlogVO blogVO, Model model) {
        model.addAttribute("blogVO", blogVO);
        return "cop/bls/blogDetail";
    }

    @PostMapping(value = "/blogInsertView")
    public String blogInsertView(BlogVO blogVO, Model model) {
        model.addAttribute("blogVO", blogVO);
        return "cop/bls/blogInsert";
    }

    @PostMapping(value = "/blogUpdateView")
    @OwnerCheck("blog")
    public String blogUpdateView(BlogVO blogVO, Model model) {
        model.addAttribute("blogVO", blogVO);
        return "cop/bls/blogUpdate";
    }

    @PostMapping(value = "/blogList")
    public ResponseEntity<?> blogList(@ModelAttribute BlogVO blogVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(blogVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        blogVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        blogVO.setLastIndex(paginationInfo.getLastRecordIndex());
        blogVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<BlogDTO> list = service.list(blogVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("blogList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/blogDetail")
    public ResponseEntity<?> blogDetail(@ModelAttribute BlogVO blogVO) {
        BlogDTO result = service.detail(blogVO);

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

    @PostMapping(value = "/blogInsert")
    public ResponseEntity<?> blogInsert(@Valid @ModelAttribute BlogVO blogVO, BindingResult bindingResult, HttpServletRequest request) {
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
        BlogVO result = service.insert(blogVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/blogUpdate")
    @OwnerCheck("blog")
    public ResponseEntity<?> blogUpdate(@Valid @ModelAttribute BlogVO blogVO, BindingResult bindingResult, HttpServletRequest request) {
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
        BlogVO result = service.update(blogVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

}
