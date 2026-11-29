package egovframework.com.cop.cmy.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.cmy.api.CommunityNameApi;
import egovframework.com.cop.cmy.service.BbsMasterVO;
import egovframework.com.cop.cmy.service.CommunityVO;
import egovframework.com.cop.cmy.service.EgovBbsMasterService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("cmyEgovBbsMasterController")
@RequestMapping("/cop/cmy")
@RequiredArgsConstructor
public class EgovBbsMasterController {

    private final EgovBbsMasterService service;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeService;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final CommunityNameApi communityNameApi;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    /**
     * 상세 화면에 표시하는 주소(/cop/cmy/communityBoardList?cmmntyId=...)로 바로 들어온 경우 게시판 목록을 표시한다.
     */
    @GetMapping(value = "/communityBoardList")
    public String communityBoardListAddress(@RequestParam("cmmntyId") String cmmntyId, BbsMasterVO bbsMasterVO, Model model) {
        String name = communityNameApi.findNameInUse(cmmntyId).orElse(null);
        if (name == null) {
            return "redirect:/cop/cmy/communityListView";
        }
        bbsMasterVO.setCmmntyId(cmmntyId);
        bbsMasterVO.setCmmntyNm(name);
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @PostMapping(value = "/communityBoardList")
    public String communityBoardList(CommunityVO communityVO, BbsMasterVO bbsMasterVO, Model model) {
        bbsMasterVO.setCmmntyId(communityVO.getCmmntyId());
        bbsMasterVO.setCmmntyNm(communityVO.getCmmntyNm());
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @RequestMapping(value = "/bbsMasterListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String bbsMasterListView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @PostMapping(value = "/bbsMasterDetailView")
    public String bbsMasterDetailView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterDetail";
    }

    @PostMapping(value = "/bbsMasterInsertView")
    public String bbsMasterInsertView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterInsert";
    }

    @PostMapping(value = "/bbsMasterUpdateView")
    @OwnerCheck("bbsMaster")
    public String bbsMasterUpdateView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterUpdate";
    }

    @PostMapping(value = "/bbsMasterList")
    public ResponseEntity<?> bbsMasterList(@ModelAttribute BbsMasterVO bbsMasterVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(bbsMasterVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        bbsMasterVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        bbsMasterVO.setLastIndex(paginationInfo.getLastRecordIndex());
        bbsMasterVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<BbsMasterDTO> list = service.list(bbsMasterVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("bbsMasterList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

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

    @PostMapping(value = "/bbsMasterInsert")
    public ResponseEntity<?> bbsMasterInsert(@Valid @ModelAttribute BbsMasterVO bbsMasterVO, BindingResult bindingResult, HttpServletRequest request) {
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
        BbsMasterVO result = service.insert(bbsMasterVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/bbsMasterUpdate")
    @OwnerCheck("bbsMaster")
    public ResponseEntity<?> bbsMasterUpdate(@Valid @ModelAttribute BbsMasterVO bbsMasterVO, BindingResult bindingResult, HttpServletRequest request) {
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
        BbsMasterVO result = service.update(bbsMasterVO, userInfo);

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
