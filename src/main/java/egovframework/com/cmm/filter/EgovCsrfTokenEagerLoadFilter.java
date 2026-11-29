package egovframework.com.cmm.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * CSRF 토큰 선(先)로딩 필터
 * Spring Security 6 은 CSRF 토큰을 지연 로딩하므로, 뷰 렌더링 중 응답이 commit 된 뒤 세션을 만들려다 실패하지 않도록
 * 필터 단계에서 토큰을 미리 로딩해 세션(JSESSIONID)을 먼저 생성한다.
 */
public class EgovCsrfTokenEagerLoadFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        filterChain.doFilter(request, response);
    }

}
