package egovframework.com.sym;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovCmmnCodeWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/sym/ccm/cca/css/**", "/sym/ccm/ccc/css/**", "/sym/ccm/cde/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/sym/ccm/cca/js/**", "/sym/ccm/ccc/js/**", "/sym/ccm/cde/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/sym/ccm/cca/img/**", "/sym/ccm/ccc/img/**", "/sym/ccm/cde/img/**")
                .addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/sym/ccm/cca/fonts/**", "/sym/ccm/ccc/fonts/**", "/sym/ccm/cde/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
    }

}
