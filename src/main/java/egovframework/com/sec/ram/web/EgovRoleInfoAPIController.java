package egovframework.com.sec.ram.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.sec.event.RoleMetadataChangedEvent;
import egovframework.com.sec.ram.service.AuthorRoleRelatedVO;
import egovframework.com.sec.ram.service.EgovAuthorRoleService;
import egovframework.com.sec.ram.service.RoleInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller("ramEgovRoleInfoAPIController")
@RequestMapping("/sec/ram")
@RequiredArgsConstructor
@Slf4j
public class EgovRoleInfoAPIController {

    private final EgovAuthorRoleService service;
    private final ApplicationEventPublisher eventPublisher;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @PostMapping(value = "/roleInfoList")
    public ResponseEntity<?> roleInfoList(@ModelAttribute AuthorRoleRelatedVO authorRoleRelatedVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(authorRoleRelatedVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        authorRoleRelatedVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        authorRoleRelatedVO.setLastIndex(paginationInfo.getLastRecordIndex());
        authorRoleRelatedVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<RoleInfoDTO> list = service.list(authorRoleRelatedVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("roleInfoList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/roleInfoInsert")
    @Transactional
    public ResponseEntity<?> roleInfoInsert(
            @RequestParam String authorCodes,
            @RequestParam String roleCodes,
            @RequestParam String regYns,
            @ModelAttribute AuthorRoleRelatedVO authorRoleRelatedVO,
            HttpServletRequest request
    ) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        String[] strAuthorCodes = authorCodes.split(";");
        String[] strRoleCodes = roleCodes.split(";");
        String[] strRegYns = regYns.split(";");

        if (strAuthorCodes.length != strRoleCodes.length || strAuthorCodes.length != strRegYns.length) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "authorCodes, roleCodes, regYns must have the same number of elements.");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        boolean result = false;
        for (int i = 0; i < strAuthorCodes.length; i++) {
            authorRoleRelatedVO.setAuthorCode(strAuthorCodes[i]);
            authorRoleRelatedVO.setRoleCode(strRoleCodes[i]);

            if ("Y".equals(strRegYns[i])) {
                result = service.delete(authorRoleRelatedVO, userInfo);
                service.insert(authorRoleRelatedVO, userInfo);
            } else {
                result = service.delete(authorRoleRelatedVO, userInfo);
            }
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            // 커밋 후 인가 메타데이터 재적재 (login 모듈 리스너)
            eventPublisher.publishEvent(RoleMetadataChangedEvent.now());

            response.put("status", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

}
