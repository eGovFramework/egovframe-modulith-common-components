package egovframework.com;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
// @SpringBootApplication 기본 스캔과 같은 제외 필터 (@TestConfiguration, 자동 구성 클래스 제외)
@ComponentScan(basePackages = {"egovframework.com", "org.egovframe.boot"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class),
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = AutoConfigurationExcludeFilter.class)})
public class EgovModulithApplication {

    public static void main(String[] args) {
        SpringApplication.run(EgovModulithApplication.class, args);
    }

}
