package egovframework.com.cmm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 이벤트 유실 보정용 @Scheduled 작업 활성화 (검색 색인 재처리, 인가 메타데이터 주기 재적재)
 */
@Configuration
@EnableScheduling
public class EgovSchedulingConfig {
}
