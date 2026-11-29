package egovframework.com.sec;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovAuthorWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/sec/gmt/css/**", "/sec/ram/css/**", "/sec/rgm/css/**", "/sec/rmt/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/sec/gmt/js/**", "/sec/ram/js/**", "/sec/rgm/js/**", "/sec/rmt/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/sec/gmt/img/**", "/sec/ram/img/**", "/sec/rgm/img/**", "/sec/rmt/img/**")
                .addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/sec/gmt/fonts/**", "/sec/ram/fonts/**", "/sec/rgm/fonts/**", "/sec/rmt/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
    }

}
