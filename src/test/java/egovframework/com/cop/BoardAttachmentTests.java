package egovframework.com.cop;

import egovframework.com.cop.brd.service.BbsVO;
import egovframework.com.cop.brd.service.EgovBoardService;
import egovframework.com.cop.brd.service.EgovFileService;
import egovframework.com.cop.brd.service.FileVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "datasource.url=jdbc:hsqldb:mem:boardAttachments;shutdown=true",
        "datasource.driver-class-name=org.hsqldb.jdbc.JDBCDriver",
        "datasource.username=sa", "datasource.password=",
        "spring.sql.init.schema-locations=classpath:db/hsql/com_DDL_hsql.sql",
        "spring.sql.init.data-locations=classpath:db/hsql/com_DML_hsql.sql",
        "opensearch.synclog.enabled=false"
})
@DirtiesContext
class BoardAttachmentTests {

    private static final Map<String, String> AUTHOR = Map.of("uniqId", "USRCNFRM_99999999999", "userName", "웹마스터");
    private static final byte[] GIF = Base64.getDecoder().decode("R0lGODlhAQABAIAAAAAAAP///ywAAAAAAQABAAACAUwAOw==");

    @TempDir
    static Path uploadDir;

    @DynamicPropertySource
    static void configureUploadDir(DynamicPropertyRegistry registry) {
        registry.add("file.board.upload-dir", () -> uploadDir.toString());
    }

    @Autowired
    EgovBoardService boardService;

    @Autowired
    EgovFileService fileService;

    @ParameterizedTest
    @NullAndEmptySource
    void firstUploadOnUpdateLinksFilesToPost(String submittedId) throws Exception {
        BbsVO post = boardService.insert(newPost(), List.of(), AUTHOR);
        post.setAtchFileId(submittedId);

        boardService.update(post, List.of(image("first.gif"), image("second.gif")), AUTHOR);

        String id = boardService.detail(post, AUTHOR).getAtchFileId();
        assertThat(id).isNotBlank();
        List<FileVO> files = fileService.selectFileInfs(id);
        assertThat(files).extracting(FileVO::getOrignlFileNm).containsExactlyInAnyOrder("first.gif", "second.gif");
        for (FileVO file : files) {
            assertThat(Files.readAllBytes(uploadDir.resolve(file.getStreFileNm()))).isEqualTo(GIF);
        }
    }

    @Test
    void appendUsesThePostsStoredFileGroup() throws Exception {
        BbsVO post = boardService.insert(newPost(), List.of(image("original.gif")), AUTHOR);
        String id = post.getAtchFileId();
        post.setAtchFileId(null);

        boardService.update(post, List.of(image("added.gif")), AUTHOR);

        assertThat(boardService.detail(post, AUTHOR).getAtchFileId()).isEqualTo(id);
        assertThat(fileService.selectFileInfs(id)).extracting(FileVO::getOrignlFileNm)
                .containsExactlyInAnyOrder("original.gif", "added.gif");
    }

    @Test
    void submittedFileGroupCannotRedirectAttachmentsToAnotherPost() throws Exception {
        BbsVO other = boardService.insert(newPost(), List.of(image("other.gif")), AUTHOR);
        BbsVO post = boardService.insert(newPost(), List.of(), AUTHOR);
        post.setAtchFileId(other.getAtchFileId());

        boardService.update(post, List.of(image("own.gif")), AUTHOR);

        String id = boardService.detail(post, AUTHOR).getAtchFileId();
        assertThat(id).isNotBlank().isNotEqualTo(other.getAtchFileId());
        assertThat(fileService.selectFileInfs(id)).extracting(FileVO::getOrignlFileNm).containsExactly("own.gif");
        assertThat(fileService.selectFileInfs(other.getAtchFileId())).extracting(FileVO::getOrignlFileNm)
                .containsExactly("other.gif");
    }

    @Test
    void rejectedFilesDoNotCreateOrReplaceAGroup() throws Exception {
        BbsVO post = boardService.insert(newPost(), List.of(image("rejected.txt")), AUTHOR);
        assertThat(boardService.detail(post, AUTHOR).getAtchFileId()).isNull();

        BbsVO attached = boardService.insert(newPost(), List.of(image("kept.gif")), AUTHOR);
        String id = attached.getAtchFileId();
        attached.setAtchFileId(null);
        boardService.update(attached, List.of(new MockMultipartFile("fileList", new byte[0])), AUTHOR);

        assertThat(boardService.detail(attached, AUTHOR).getAtchFileId()).isEqualTo(id);
        assertThat(fileService.selectFileInfs(id)).extracting(FileVO::getOrignlFileNm).containsExactly("kept.gif");
    }

    private BbsVO newPost() {
        BbsVO post = new BbsVO();
        post.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        post.setNttSj("첨부파일 수정");
        post.setNttCn("첨부파일 본문");
        return post;
    }

    private MockMultipartFile image(String name) {
        return new MockMultipartFile("fileList", name, "image/gif", GIF);
    }
}
