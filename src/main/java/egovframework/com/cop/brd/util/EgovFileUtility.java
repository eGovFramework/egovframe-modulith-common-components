package egovframework.com.cop.brd.util;

import egovframework.com.cop.brd.service.FileVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;

@Component
@Slf4j
public class EgovFileUtility {

    private static final Tika TIKA = new Tika();
    private static final Pattern UNSAFE_FILENAME_CHARS =
            Pattern.compile("[\\p{Cntrl}<>:\"/\\\\|?*]");
    @Value("${file.board.upload-dir:#{systemProperties['user.home'] + '/upload/board'}}")
    private String uploadDir;
    @Value("${file.board.allowed-extensions:jpg,jpeg,gif,bmp,png,pdf}")
    private String allowedExtensions;
    @Value("${file.max-file-size:1048576}")
    private Long maxFileSize;

    public List<FileVO> parseFile(List<MultipartFile> files) throws IOException {
        List<FileVO> result = new ArrayList<>();

        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
            log.error("##### Upload directory creation failed");
        } else {
            log.debug("##### Upload directory created successfully");
        }

        log.debug("##### files size >>> {}", files.size());

        int fileSn = 0;
        for (MultipartFile file : files) {
            log.debug("##### Processing file: {}", file.getOriginalFilename());

            boolean isValid = true;
            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null || originalFileName.isBlank()) {
                continue;
            }

            String safeName = sanitizeFilename(originalFileName);
            Path targetPath = Paths.get(uploadDir).resolve(safeName).normalize();

            if (file.isEmpty()) {
                log.warn("##### Skipping empty file");
                isValid = false;
            } else if (file.getSize() > maxFileSize) {
                log.error("##### The file size exceeds the limit");
                isValid = false;
            } else if (!targetPath.startsWith(Paths.get(uploadDir))) {
                log.error("##### Invalid file path");
                isValid = false;
            } else if (!validFileType(file) || !validFileExtension(safeName)) {
                log.error("##### File type not allowed");
                isValid = false;
            }

            if (!isValid) {
                continue;
            }

            String newFileName = newFileName();
            File destinationFile = new File(uploadDir, newFileName);
            file.transferTo(destinationFile);

            FileVO fileVO = new FileVO();
            fileVO.setUseAt("Y");
            fileVO.setFileSn(String.valueOf(fileSn++));
            fileVO.setFileStreCours(uploadDir);
            fileVO.setStreFileNm(newFileName);
            fileVO.setOrignlFileNm(safeName);
            int dot = safeName.lastIndexOf('.');
            fileVO.setFileExtsn(dot >= 0 ? safeName.substring(dot + 1) : "");
            fileVO.setFileSize(file.getSize());
            result.add(fileVO);
        }

        return result;
    }

    private boolean validFileType(MultipartFile file) throws IOException {
        String contentType;
        try (InputStream in = file.getInputStream()) {
            contentType = TIKA.detect(in);
        }
        return contentType != null && (contentType.startsWith("image/") || contentType.equals("application/pdf"));
    }

    private boolean validFileExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return false;
        }
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return Arrays.stream(allowedExtensions.split(",")).map(String::trim).anyMatch(extension::equals);
    }

    private String sanitizeFilename(String original) {
        if (original == null) {
            return "untitled";
        }
        String name = original.replaceAll("[\\\\/]", "_");
        name = UNSAFE_FILENAME_CHARS.matcher(name).replaceAll("_");
        if (name.length() > 200) {
            name = name.substring(0, 200);
        }
        if (name.isBlank()) {
            name = "untitled";
        }
        return name;
    }

    private String newFileName() {
        return "BBS_" + UUID.randomUUID();
    }

}
