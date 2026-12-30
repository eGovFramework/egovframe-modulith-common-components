package egovframework.com.cop.brd.service;

import egovframework.com.cop.brd.service.impl.EgovFileServiceImpl;
import egovframework.com.cop.brd.util.EgovBoardUtility;
import egovframework.com.cop.brd.entity.FileDetail;
import egovframework.com.cop.brd.entity.FileDetailId;
import egovframework.com.cop.brd.repository.EgovFileDetailRepository;
import egovframework.com.cop.brd.service.FileVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 첨부 상세 다운로드의 미확인 PK 조회 검증.
 * 없는 (atchFileId, fileSn)으로 조회하면 NoSuchElementException 대신
 * IllegalStateException("첨부파일을 찾을 수 없습니다.")이 발생해야 한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AttachmentDownloadNpeTests {

    @Autowired
    EgovFileServiceImpl fileService;

    @Test
    void nonexistentFileThrowsIllegalStateInsteadOfNpe() {
        FileVO vo = new FileVO();
        vo.setAtchFileId("ATCHEFILE_NONEXISTENT");
        vo.setFileSn("999");

        assertThatThrownBy(() -> fileService.detailFileInf(vo))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("첨부파일을 찾을 수 없습니다");
    }
}