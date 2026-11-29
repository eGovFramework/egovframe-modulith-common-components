package egovframework.com.uat.uia;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovLoginWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uat/uia/css/**").addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/uat/uia/js/**").addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/uat/uia/img/**").addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/uat/uia/fonts/**").addResourceLocations("classpath:/static/fonts/");
    }

}
