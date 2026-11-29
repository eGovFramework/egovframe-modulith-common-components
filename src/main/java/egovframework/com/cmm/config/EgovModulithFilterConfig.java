package egovframework.com.cmm.config;

import egovframework.com.cmm.filter.EgovCsrfTokenEagerLoadFilter;
import egovframework.com.cmm.filter.EgovHtmlTagFilter;
import egovframework.com.cmm.filter.EgovSecurityHeaderFilter;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * 전역 필터 등록 (보안 헤더, CSRF 토큰 선로딩, 요청 파라미터 HTML 이스케이프)
 */
@Configuration
public class EgovModulithFilterConfig {

    @Bean
    public FilterRegistrationBean<EgovHtmlTagFilter> egovHtmlTagFilter() {
        FilterRegistrationBean<EgovHtmlTagFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new EgovHtmlTagFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<EgovSecurityHeaderFilter> securityHeaderFilter() {
        FilterRegistrationBean<EgovSecurityHeaderFilter> registration = new FilterRegistrationBean<>(new EgovSecurityHeaderFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<EgovCsrfTokenEagerLoadFilter> csrfTokenEagerLoadFilter() {
        FilterRegistrationBean<EgovCsrfTokenEagerLoadFilter> registration = new FilterRegistrationBean<>(new EgovCsrfTokenEagerLoadFilter());
        registration.addUrlPatterns("/*");
        // Spring Security 필터체인(DEFAULT_FILTER_ORDER) 의 CsrfFilter 직후 실행
        registration.setOrder(SecurityProperties.DEFAULT_FILTER_ORDER + 1);
        return registration;
    }

}
