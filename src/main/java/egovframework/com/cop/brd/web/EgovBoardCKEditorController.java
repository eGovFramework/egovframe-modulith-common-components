package egovframework.com.cop.brd.web;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Slf4j
public class EgovBoardCKEditorController {

    @Value("${file.ck.upload-dir:#{systemProperties['user.home'] + '/upload/ckeditor'}}")
    private String uploadDir;
    @Value("${file.ck.allowed-extensions:jpg,jpeg,gif,bmp,png}")
    private String allowedExtensions;
    @Value("${file.max-file-size:1048576}")
    private Long maxFileSize;
    private Set<String> allowedExtensionSet;

    @PostConstruct
    public void init() {
        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
            log.warn("Failed to create upload directory >>> {}", uploadDir);
        }

        allowedExtensionSet = Arrays.stream(allowedExtensions.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    @PostMapping("/cop/brd/ckImageUpload")
    public Map<String, Object> ckImageUpload(MultipartRequest request) throws IOException {
        Map<String, Object> response = new HashMap<>();

        MultipartFile uploadFile = request.getFile("upload");

        if (ObjectUtils.isEmpty(uploadFile)) {
            response.put("uploaded", 0);
            response.put("error", "No files uploaded.");
            return response;
        }

        if (uploadFile.getSize() > maxFileSize) {
            response.put("uploaded", 0);
            response.put("error", "File size exceeds the maximum limit.");
            return response;
        }

        String newFileName = getFileName(uploadFile);

        if (!isValidImageFile(newFileName)) {
            response.put("uploaded", 0);
            response.put("error", "Invalid file type.");
            return response;
        }

        // 확장자 위조 방지: 실제 이미지로 디코딩되는지 확인
        if (!isActuallyImage(uploadFile)) {
            response.put("uploaded", 0);
            response.put("error", "Invalid file content.");
            return response;
        }

        File destinationFile = new File(uploadDir, newFileName);
        uploadFile.transferTo(destinationFile);

        String fileUrl = "/cop/brd/ckeditor/" + newFileName;
        response.put("url", fileUrl);

        return response;
    }

    private boolean isActuallyImage(MultipartFile uploadFile) {
        try (InputStream is = uploadFile.getInputStream()) {
            BufferedImage image = ImageIO.read(is);
            return image != null;
        } catch (IOException e) {
            log.warn("Failed to validate image content >>> {}", e.getMessage());
            return false;
        }
    }

    private String resolveImageContentType(String fileName) {
        switch (getExtension(fileName)) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "png":
                return "image/png";
            default:
                return "application/octet-stream";
        }
    }

    @GetMapping("/cop/brd/ckeditor/{filename}")
    public void ckeditorImage(@PathVariable String filename, HttpServletResponse response) {
        if (!isSafeFilename(filename)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Path basePath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(filename).normalize();

        // 경로 이탈 차단
        if (!filePath.startsWith(basePath) || !Files.isRegularFile(filePath)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        File file = filePath.toFile();

        // MIME 스니핑에 의한 XSS 방지
        response.setContentType(resolveImageContentType(filename));
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");

        try (FileInputStream fis = new FileInputStream(file);
             ServletOutputStream outStream = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                outStream.write(buffer, 0, bytesRead);
            }
            outStream.flush();
        } catch (IOException e) {
            log.warn("Failed to create image >>> {}", e.getMessage());
        }
    }

    private String getFileName(MultipartFile uploadFile) {
        return UUID.randomUUID() + "." + getExtension(uploadFile.getOriginalFilename());
    }

    private String getExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private boolean isValidImageFile(String fileName) {
        return allowedExtensionSet.contains(getExtension(fileName));
    }

    private boolean isSafeFilename(String filename) {
        if (ObjectUtils.isEmpty(filename)) {
            return false;
        }

        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return false;
        }

        Path normalized = Paths.get(filename).normalize();
        return normalized.getNameCount() == 1 && filename.equals(normalized.toString());
    }

}
