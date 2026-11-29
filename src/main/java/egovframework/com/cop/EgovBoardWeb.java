package egovframework.com.cop;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 모듈 정적 리소스 핸들러
 */
@Configuration
public class EgovBoardWeb implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/cop/bbs/css/**", "/cop/bls/css/**", "/cop/brd/css/**", "/cop/cmy/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/cop/bbs/js/**", "/cop/bls/js/**", "/cop/brd/js/**", "/cop/cmy/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/cop/bbs/img/**", "/cop/bls/img/**", "/cop/brd/img/**", "/cop/cmy/img/**")
                .addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/cop/bbs/fonts/**", "/cop/bls/fonts/**", "/cop/brd/fonts/**", "/cop/cmy/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
        registry.addResourceHandler("/cop/bbs/ckeditor5_simple/**", "/cop/bls/ckeditor5_simple/**", "/cop/brd/ckeditor5_simple/**", "/cop/cmy/ckeditor5_simple/**")
                .addResourceLocations("classpath:/static/ckeditor5/");
    }

}
