package egovframework.com.ext;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 검색 설정(JSON) 로더
 */
@Slf4j
@Component
public class ConfigUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Value("${app.search-config-path:}")
    private String configPath;

    /**
     * 설정 파일을 읽어 ${HOME} 을 해석한 EgovSearchConfig 를 반환한다. 미설정·오류 시 null.
     */
    public EgovSearchConfig loadConfig() {
        if (configPath == null || configPath.isBlank()) {
            log.debug("app.search-config-path 미설정, 검색 설정 로드 생략");
            return null;
        }

        try {
            Path path = Paths.get(configPath);
            if (!Files.isRegularFile(path)) {
                log.error("설정 파일이 존재하지 않거나 파일이 아님: {}", configPath);
                return null;
            }

            EgovSearchConfig config = MAPPER.readValue(path.toFile(), EgovSearchConfig.class);
            resolve(config::getModelPath, config::setModelPath);
            resolve(config::getTokenizerPath, config::setTokenizerPath);
            resolve(config::getStopTagsPath, config::setStopTagsPath);
            resolve(config::getSynonymsPath, config::setSynonymsPath);
            resolve(config::getDictionaryRulesPath, config::setDictionaryRulesPath);
            return config;
        } catch (IOException | InvalidPathException e) {
            log.error("Failed to load search config: {}", e.getMessage(), e);
            return null;
        }
    }

    private void resolve(Supplier<String> getter, Consumer<String> setter) {
        if (getter.get() != null) {
            setter.accept(resolvePath(getter.get()));
        }
    }

    /**
     * ${HOME} 을 사용자 홈 경로로 치환하고 경로를 정규화한다.
     */
    public String resolvePath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        if (path.contains("${HOME}")) {
            path = path.replace("${HOME}", homePath());
        }
        return normalizePath(path);
    }

    private String homePath() {
        String home = System.getenv("HOME");
        if (home == null || home.isEmpty()) {
            home = System.getenv("USERPROFILE");
        }
        if (home == null || home.isEmpty()) {
            home = System.getProperty("user.home");
        }
        return home;
    }

    private String normalizePath(String path) {
        String normalized = path.replace('\\', '/');
        if (!"/".equals(File.separator)) {
            normalized = normalized.replace('/', File.separatorChar);
        }
        try {
            return Paths.get(normalized).normalize().toString();
        } catch (InvalidPathException e) {
            log.warn("유효하지 않은 경로: {}", normalized, e);
            return normalized;
        }
    }
}
