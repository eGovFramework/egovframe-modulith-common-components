package egovframework.com.uat.uap;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovLoginPolicyWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uat/uap/css/**").addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/uat/uap/js/**").addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/uat/uap/img/**").addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/uat/uap/fonts/**").addResourceLocations("classpath:/static/fonts/");
    }

}
