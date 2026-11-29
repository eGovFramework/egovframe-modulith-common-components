package egovframework.com.uss.olp.qim.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.cmm.security.ownership.OwnerCheck;
import egovframework.com.uss.olp.qim.service.EgovQustnrItemService;
import egovframework.com.uss.olp.qim.service.QustnrIemDTO;
import egovframework.com.uss.olp.qim.service.QustnrIemVO;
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
import java.util.Map;

@Controller("qimEgovQustnrItemController")
@RequestMapping("/uss/olp/qim")
@RequiredArgsConstructor
public class EgovQustnrItemController {

    private final EgovQustnrItemService service;
    private final LoginUserContextResolver loginUserContextResolver;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final MessageSource messageSource;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/qusntrItemListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String qusntrItemListView(QustnrIemVO qustnrIemVO, Model model) {
        model.addAttribute("qustnrIemVO", qustnrIemVO);
        return "uss/olp/qim/qustnrItemList";
    }

    @PostMapping(value = "/qustnrItemDetailView")
    public String qustnrItemDetailView(QustnrIemVO qustnrIemVO, Model model) {
        model.addAttribute("qustnrIemVO", qustnrIemVO);
        return "uss/olp/qim/qustnrItemDetail";
    }

    @PostMapping(value = "/qustnrItemInsertView")
    public String qustnrItemInsertView(QustnrIemVO qustnrIemVO, Model model) {
        model.addAttribute("qustnrIemVO", qustnrIemVO);
        return "uss/olp/qim/qustnrItemInsert";
    }

    @PostMapping(value = "/qustnrItemUpdateView")
    @OwnerCheck("qustnrIem")
    public String qustnrItemUpdateView(QustnrIemVO qustnrIemVO, Model model) {
        model.addAttribute("qustnrIemVO", qustnrIemVO);
        return "uss/olp/qim/qustnrItemUpdate";
    }

    @PostMapping("/qustnrItemList")
    public ResponseEntity<?> qustnrItemList(@ModelAttribute QustnrIemVO qustnrIemVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qustnrIemVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qustnrIemVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qustnrIemVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qustnrIemVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QustnrIemDTO> list = service.list(qustnrIemVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qustnrItemList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrItemDetail")
    public ResponseEntity<?> qustnrItemDetail(@ModelAttribute QustnrIemVO qustnrIemVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QustnrIemDTO result = service.detail(qustnrIemVO, userInfo);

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

    /**
     * 등록 화면에서 설문 선택 시 시작된 설문인지 확인. 시작된 설문이면 안내메시지를 돌려준다.
     */
    @PostMapping("/qestnrStartedCheck")
    public ResponseEntity<?> qestnrStartedCheck(@ModelAttribute QustnrIemVO qustnrIemVO) {
        boolean started = service.isQestnrStarted(qustnrIemVO.getQustnrTmplatId(), qustnrIemVO.getQestnrId());
        Map<String, Object> response = new HashMap<>();
        response.put("started", started);
        if (started) {
            response.put("message", startedMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/qustnrItemInsert")
    public ResponseEntity<?> qustnrItemInsert(@Valid @ModelAttribute QustnrIemVO qustnrIemVO, BindingResult bindingResult, HttpServletRequest request) {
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

        if (service.isQestnrStarted(qustnrIemVO.getQustnrTmplatId(), qustnrIemVO.getQestnrId())) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "started");
            response.put("message", startedMessage());
            return ResponseEntity.ok(response);
        }

        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        QustnrIemVO result = service.insert(qustnrIemVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrItemUpdate")
    @OwnerCheck("qustnrIem")
    public ResponseEntity<?> qustnrItemUpdate(@Valid @ModelAttribute QustnrIemVO qustnrIemVO, BindingResult bindingResult, HttpServletRequest request) {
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
        QustnrIemVO result = service.update(qustnrIemVO, userInfo);

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value = "/qustnrItemDelete")
    @OwnerCheck("qustnrIem")
    public ResponseEntity<?> qustnrItemDelete(@ModelAttribute QustnrIemVO qustnrIemVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        boolean result = service.delete(qustnrIemVO, userInfo);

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
