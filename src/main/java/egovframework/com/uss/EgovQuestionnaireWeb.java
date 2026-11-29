package egovframework.com.uss;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovQuestionnaireWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uss/olp/qim/css/**", "/uss/olp/qmc/css/**", "/uss/olp/qqm/css/**",
                        "/uss/olp/qri/css/**", "/uss/olp/qrm/css/**", "/uss/olp/qtm/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/uss/olp/qim/js/**", "/uss/olp/qmc/js/**", "/uss/olp/qqm/js/**",
                        "/uss/olp/qri/js/**", "/uss/olp/qrm/js/**", "/uss/olp/qtm/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/uss/olp/qim/img/**", "/uss/olp/qmc/img/**", "/uss/olp/qqm/img/**",
                        "/uss/olp/qri/img/**", "/uss/olp/qrm/img/**", "/uss/olp/qtm/img/**")
                .addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/uss/olp/qim/fonts/**", "/uss/olp/qmc/fonts/**", "/uss/olp/qqm/fonts/**",
                        "/uss/olp/qri/fonts/**", "/uss/olp/qrm/fonts/**", "/uss/olp/qtm/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
    }

}
