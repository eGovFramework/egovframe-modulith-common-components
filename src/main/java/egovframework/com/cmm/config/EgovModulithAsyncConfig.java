package egovframework.com.cmm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @ApplicationModuleListener 비동기 실행 활성화 (applicationTaskExecutor 사용)
 */
@Configuration
@EnableAsync
public class EgovModulithAsyncConfig {
}
