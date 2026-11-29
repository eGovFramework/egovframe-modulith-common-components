package egovframework.com.sec.rgm.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.cmm.security.LoginUserContextResolver;
import egovframework.com.sec.rgm.service.AuthorGroupDTO;
import egovframework.com.sec.rgm.service.AuthorGroupVO;
import egovframework.com.sec.rgm.service.AuthorInfoVO;
import egovframework.com.sec.rgm.service.EgovAuthorGroupService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("rgmEgovAuthorGroupController")
@RequestMapping("/sec/rgm")
@RequiredArgsConstructor
public class EgovAuthorGroupController {

    private final EgovAuthorGroupService service;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;
    private final LoginUserContextResolver loginUserContextResolver;
    @Value("${egov.page.unit}")
    private int pageUnit;
    @Value("${egov.page.size}")
    private int pageSize;

    @RequestMapping(value = "/authorGroupListView", method = {RequestMethod.GET, RequestMethod.POST})
    public String authorGroupListView() {
        return "sec/rgm/authorGroupList";
    }

    @PostMapping(value = "/authorGroupList")
    public ResponseEntity<?> authorGroupList(@ModelAttribute AuthorGroupVO authorGroupVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(authorGroupVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        authorGroupVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        authorGroupVO.setLastIndex(paginationInfo.getLastRecordIndex());
        authorGroupVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<AuthorGroupDTO> list = service.list(authorGroupVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        List<AuthorInfoVO> authorInfoList = service.authorInfoList();

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("authorGroupList", list.getContent());
        response.put("authorInfoList", authorInfoList);
        response.put("pagination", pagination);

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/authorGroupInsert")
    public ResponseEntity<?> authorGroupInsert(
            @RequestParam String userIds,
            @RequestParam String mberTyCode,
            @RequestParam String authorCode,
            @RequestParam String regYns,
            @ModelAttribute AuthorGroupVO authorGroupVO) {
        String[] strUserIds = userIds.split(";");
        String[] strMberTyCodes = mberTyCode.split(";");
        String[] strAuthorCodes = authorCode.split(";");
        String[] strRegYns = regYns.split(";");

        service.insertOrUpdateList(strUserIds, strMberTyCodes, strAuthorCodes, strRegYns, authorGroupVO);

        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/authorGroupDelete")
    public ResponseEntity<?> authorGroupDelete(@RequestParam String userIds, @ModelAttribute AuthorGroupVO authorGroupVO, HttpServletRequest request) {
        Map<String, String> userInfo = loginUserContextResolver.resolve(request);
        String[] strUserIds = userIds.split(";");
        service.deleteList(strUserIds, authorGroupVO, userInfo);

        return ResponseEntity.ok().build();
    }

}
