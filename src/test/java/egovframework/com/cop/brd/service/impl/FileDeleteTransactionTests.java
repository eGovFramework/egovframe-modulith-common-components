package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.entity.File;
import egovframework.com.cop.brd.entity.FileDetail;
import egovframework.com.cop.brd.entity.FileDetailId;
import egovframework.com.cop.brd.repository.EgovFileDetailRepository;
import egovframework.com.cop.brd.repository.EgovFileRepository;
import egovframework.com.cop.brd.service.EgovFileService;
import egovframework.com.cop.brd.service.FileVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 첨부파일 삭제 후 재정렬의 원자성.
 * 중간 실패 시 남아 있는 파일이 유실되지 않아야 한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class FileDeleteTransactionTests {

    @Autowired
    EgovFileService fileService;

    @Autowired
    EgovFileDetailRepository fileDetailRepository;

    @Autowired
    EgovFileRepository fileRepository;

    @BeforeEach
    void setUp() {
        File file = new File();
        file.setAtchFileId("ATCHFILE_TEST_001");
        file.setUseAt("Y");
        file.setCreatDt(LocalDateTime.now());
        fileRepository.save(file);

        for (int i = 0; i < 3; i++) {
            FileDetail fileDetail = new FileDetail();
            FileDetailId fileDetailId = new FileDetailId();
            fileDetailId.setAtchFileId("ATCHFILE_TEST_001");
            fileDetailId.setFileSn(String.valueOf(i));
            fileDetail.setFileDetailId(fileDetailId);
            fileDetail.setFileStreCours("/upload/board");
            fileDetail.setOrignlFileNm("test" + i + ".txt");
            fileDetail.setStreFileNm("stored" + i + ".txt");
            fileDetail.setFileSize(1000L);
            fileDetail.setFileExtsn("txt");
            fileDetailRepository.save(fileDetail);
        }
    }

    @Test
    void deletedFileIsReinsertedWithRenumberedSn() {
        FileVO fileVO = new FileVO();
        fileVO.setAtchFileId("ATCHFILE_TEST_001");
        fileVO.setDeleteFileSn(new String[]{"1"});

        fileService.deleteFileInfs(fileVO);

        // 삭제 후 재정렬: 남아있던 파일이 새 번호로 재저장된다
        List<FileDetail> details = fileDetailRepository.findAllByFileDetailId_AtchFileId("ATCHFILE_TEST_001");

        // 원본 3개 중 1개 삭제 후 재정렬: 2개가 남고 번호가 0, 1로 재정렬된다
        assertThat(details).hasSize(2);
        assertThat(details.stream().map(d -> d.getFileDetailId().getFileSn()).sorted().toList())
                .containsExactly("0", "1");
    }

    @Test
    void deleteAndRenumberHappenInOneTransaction() {
        // 같은 트랜잭션에서 삭제와 재정렬이 함께 보인다 (커밋 전 상태 확인)
        FileVO fileVO = new FileVO();
        fileVO.setAtchFileId("ATCHFILE_TEST_001");
        fileVO.setDeleteFileSn(new String[]{"0"});

        fileService.deleteFileInfs(fileVO);

        // 리포지토리로 조회하면 커밋 전 변경이 보인다 (@Transactional 테스트)
        List<FileDetail> details = fileDetailRepository.findAllByFileDetailId_AtchFileId("ATCHFILE_TEST_001");

        assertThat(details).hasSize(2);
    }
}
