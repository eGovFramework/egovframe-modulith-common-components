package egovframework.com.uss.olp.qim.web;

import egovframework.com.cmm.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.uss.olp.qim.service.EgovQustnrItemService;
import egovframework.com.uss.olp.qim.service.QustnrIemDTO;
import egovframework.com.uss.olp.qim.service.QustnrIemVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

/**
 * 설문문항 화면의 항목 목록 팝업. 항목은 설문항목 모듈이 소유하므로 URL(/uss/olp/qqm)은 유지한 채 이 모듈에서 제공한다.
 */
@Controller("qimEgovQustnrQesitmItemAPIController")
@RequestMapping("/uss/olp/qqm")
@RequiredArgsConstructor
public class EgovQustnrQesitmItemAPIController {

    private final EgovQustnrItemService service;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;

    @PostMapping(value = "/qustnrIemList")
    public ResponseEntity<?> qustnrIemList(@RequestBody QustnrIemVO qustnrIemVO) {
        int pageUnit = 5;
        int pageSize = 5;

        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(qustnrIemVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        qustnrIemVO.setFirstIndex(paginationInfo.getCurrentPageNo() - 1);
        qustnrIemVO.setLastIndex(paginationInfo.getLastRecordIndex());
        qustnrIemVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<QustnrIemDTO> list = service.listByQesitm(qustnrIemVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "qustnrItemListLinkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("qustnrIemList", list.getContent());
        response.put("pagination", pagination);
        response.put("paginationInfo", paginationInfo);

        return ResponseEntity.ok(response);
    }

}
