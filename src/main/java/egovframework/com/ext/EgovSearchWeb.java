package egovframework.com.ext;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovSearchWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/ext/ops/css/**").addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/ext/ops/js/**").addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/ext/ops/img/**").addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/ext/ops/fonts/**").addResourceLocations("classpath:/static/fonts/");
    }

}
