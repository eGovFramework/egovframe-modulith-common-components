package egovframework.com.uss.olp.qri.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.uss.olp.qri.service.*;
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
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("qriEgovQustnrRspnsResultController")
@RequestMapping("/uss/olp/qri")
@RequiredArgsConstructor
public class EgovQustnrRspnsResultController {

    private final EgovQustnrRspnsResultService service;
    private final EgovQestnrInfoService qustnrInfoService;
    private final EgovQustnrQesitmService qustnrQesitmService;
    private final EgovQustnrIemService qustnrIemService;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final MessageSource messageSource;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/qustnrRspnsResultListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String qustnrRspnsResultListView(QustnrRspnsResultVO qustnrRspnsResultVO, Model model) {
        model.addAttribute("qustnrRspnsResultVO", qustnrRspnsResultVO);
        return "uss/olp/qri/qustnrRspnsResultList";
    }

    /**
     * 설문조사 화면 진입 전 설문기간 확인. 기간 밖이면 안내메시지를 돌려주고 화면은 전환하지 않는다.
     */
    @PostMapping("/qustnrPeriodCheck")
    public ResponseEntity<?> qustnrPeriodCheck(@ModelAttribute QustnrRspnsResultVO qustnrRspnsResultVO) {
        boolean open = service.isOpen(qustnrRspnsResultVO);
        Map<String, Object> response = new HashMap<>();
        response.put("open", open);
        if (!open) {
            response.put("message", periodMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrRspnsResultInsertView")
    public String qustnrRspnsResultInsertView(QustnrRspnsResultVO qustnrRspnsResultVO, Model model) {
        model.addAttribute("qustnrRspnsResultVO", qustnrRspnsResultVO);
        return "uss/olp/qri/qustnrRspnsResultInsert";
    }

    @PostMapping("/qustnrRspnsResultList")
    public ResponseEntity<?> qustnrRspnsResultList(@ModelAttribute QustnrRspnsResultVO qustnrRspnsResultVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qustnrRspnsResultVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qustnrRspnsResultVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qustnrRspnsResultVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qustnrRspnsResultVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QustnrRspnsResultDTO> list = service.list(qustnrRspnsResultVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qustnrRspnsResultList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/qustnrRspnsResultInsert")
    public ResponseEntity<?> qustnrRspnsResultInsert(@Valid @ModelAttribute QustnrRspnsResultVO qustnrRspnsResultVO, BindingResult bindingResult, HttpServletRequest request) {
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

        if (!service.isOpen(qustnrRspnsResultVO)) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "period");
            response.put("message", periodMessage());
            return ResponseEntity.ok(response);
        }

        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.insert(qustnrRspnsResultVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/qustnrRspnsResultStats")
    public ResponseEntity<?> qustnrRspnsResultStats(@RequestBody QustnrRspnsResultVO qustnrRspnsResultVO, HttpServletRequest request) {
        QestnrInfoDTO qestnrInfo = qustnrInfoService.detail(qustnrRspnsResultVO);
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        List<QustnrQesitmDTO> qustnrQesitmList = qustnrQesitmService.qustnrQesitmList(qustnrRspnsResultVO);
        List<QustnrIemDTO> qustnrIemList = qustnrIemService.qustnrIemList(qustnrRspnsResultVO);
        List<QustnrRspnsResultMCStatsDTO> qustnrRspnsResultMCStats = service.qustnrRspnsResultMCStats(qustnrRspnsResultVO, userInfo);
        List<QustnrRspnsResultESStatsDTO> qustnrRspnsResultESStats = service.qustnrRspnsResultESStats(qustnrRspnsResultVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        response.put("qestnrInfo", qestnrInfo);
        response.put("qustnrQesitmList", qustnrQesitmList);
        response.put("qustnrIemList", qustnrIemList);
        response.put("qustnrRspnsResultMCStats", qustnrRspnsResultMCStats);
        response.put("qustnrRspnsResultESStats", qustnrRspnsResultESStats);

        return ResponseEntity.ok(response);
    }

    private String periodMessage() {
        return messageSource.getMessage("fail.qustnrPeriod.msg", null, LocaleContextHolder.getLocale());
    }

}
