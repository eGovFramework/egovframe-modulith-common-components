package egovframework.com.cmm.filter;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 요청 파라미터 HTML 이스케이프: 게시글 등록·수정의 내용(nttCn)만 제외(서비스에서 허용 태그 정제)한다.
 */
class EgovHtmlTagFilterTests {

    private static final String HTML = "<p>내용</p>";
    private static final String ESCAPED = "&lt;p&gt;내용&lt;/p&gt;";

    private static HttpServletRequest filter(String path) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
        request.setServletPath(path);
        request.addParameter("nttCn", HTML);
        request.addParameter("nttSj", HTML);

        AtomicReference<ServletRequest> passed = new AtomicReference<>();
        new EgovHtmlTagFilter().doFilter(request, new MockHttpServletResponse(), (req, res) -> passed.set(req));
        return (HttpServletRequest) passed.get();
    }

    @Test
    void boardContentIsPassedRawOnInsertAndUpdate() throws Exception {
        for (String path : new String[]{"/cop/brd/boardInsert", "/cop/brd/boardUpdate"}) {
            HttpServletRequest filtered = filter(path);
            assertThat(filtered.getParameter("nttCn")).isEqualTo(HTML);
            assertThat(filtered.getParameterValues("nttCn")).containsExactly(HTML);
            assertThat(filtered.getParameterMap().get("nttCn")).containsExactly(HTML);
            // 같은 요청의 다른 파라미터는 계속 이스케이프
            assertThat(filtered.getParameter("nttSj")).isEqualTo(ESCAPED);
        }
    }

    @Test
    void boardContentIsEscapedOnOtherPaths() throws Exception {
        HttpServletRequest filtered = filter("/cop/brd/insertComment");
        assertThat(filtered.getParameter("nttCn")).isEqualTo(ESCAPED);
    }

}
