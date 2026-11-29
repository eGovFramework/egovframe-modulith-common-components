package egovframework.com.cop.cmy.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.cop.cmy.service.CommunityDTO;
import egovframework.com.cop.cmy.service.CommunityVO;
import egovframework.com.cop.cmy.service.EgovCommunityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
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

@Controller("cmyEgovCommunityController")
@RequestMapping("/cop/cmy")
@RequiredArgsConstructor
public class EgovCommunityController {

    private final EgovCommunityService service;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/communityListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String communityListView(CommunityVO communityVO, Model model) {
        model.addAttribute("communityVO", communityVO);
        return "cop/cmy/communityList";
    }

    @PostMapping(value = "/communityDetailView")
    public String communityDetailView(CommunityVO communityVO, Model model) {
        model.addAttribute("communityVO", communityVO);
        return "cop/cmy/communityDetail";
    }

    @PostMapping(value = "/communityInsertView")
    public String communityInsertView(CommunityVO communityVO, Model model) {
        model.addAttribute("communityVO", communityVO);
        return "cop/cmy/communityInsert";
    }

    @PostMapping(value = "/communityUpdateView")
    @OwnerCheck("community")
    public String communityUpdateView(CommunityVO communityVO, Model model) {
        model.addAttribute("communityVO", communityVO);
        return "cop/cmy/communityUpdate";
    }

    @PostMapping(value = "/communityList")
    public ResponseEntity<?> communityList(@ModelAttribute CommunityVO communityVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(communityVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        communityVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        communityVO.setLastIndex(paginationInfo.getLastRecordIndex());
        communityVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<CommunityDTO> list = service.list(communityVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("communityList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/communityDetail")
    public ResponseEntity<?> communityDetail(@ModelAttribute CommunityVO communityVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        CommunityDTO result = service.detail(communityVO, userInfo);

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

    @PostMapping(value = "/communityInsert")
    public ResponseEntity<?> communityInsert(@Valid @ModelAttribute CommunityVO communityVO, BindingResult bindingResult, HttpServletRequest request) {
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
        CommunityVO result = service.insert(communityVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/communityUpdate")
    @OwnerCheck("community")
    public ResponseEntity<?> communityUpdate(@Valid @ModelAttribute CommunityVO communityVO, BindingResult bindingResult, HttpServletRequest request) {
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
        CommunityVO result;
        try {
            result = service.update(communityVO, userInfo);
        } catch (IllegalStateException e) {
            return responseEntityForCommunityAuthorException(e);
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 커뮤니티 수정 서비스에서 던지는 {@link IllegalStateException}을 HTTP 상태·본문으로 변환한다.
     */
    private ResponseEntity<?> responseEntityForCommunityAuthorException(IllegalStateException e) {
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
