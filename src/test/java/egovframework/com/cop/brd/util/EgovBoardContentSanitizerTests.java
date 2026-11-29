package egovframework.com.cop.brd.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 게시글 내용(CKEditor HTML) 정제: 에디터 서식은 유지하고 스크립트 실행 경로는 제거한다. (저장·조회 공통)
 */
class EgovBoardContentSanitizerTests {

    @Test
    void keepsEditorFormatting() {
        String html = "<p><strong>굵게</strong> <i>기울임</i></p>"
                + "<figure class=\"image image_resized\" style=\"width:50%;\"><img src=\"/cop/brd/ckeditor/a.png\" alt=\"그림\"></figure>"
                + "<figure class=\"table\"><table><tbody><tr><td>칸</td></tr></tbody></table></figure>"
                + "<ul class=\"todo-list\"><li><label class=\"todo-list__label\"><input type=\"checkbox\" checked> 할일</label></li></ul>"
                + "<p><a href=\"https://www.egovframe.go.kr\">링크</a></p>";

        String result = EgovBoardContentSanitizer.sanitize(html);

        assertThat(result)
                .contains("<strong>굵게</strong>")
                .contains("<figure class=\"image image_resized\" style=\"width:50%;\">")
                .contains("<img src=\"/cop/brd/ckeditor/a.png\" alt=\"그림\">")
                .contains("<table>")
                .contains("<input type=\"checkbox\" checked disabled>")
                .contains("<a href=\"https://www.egovframe.go.kr\">링크</a>");
    }

    @Test
    void removesScriptVectors() {
        String html = "<p onclick=\"alert(1)\">본문</p><script>alert(2)</script>"
                + "<img src=\"x\" onerror=\"alert(3)\"><a href=\"javascript:alert(4)\">링크</a>"
                + "<iframe src=\"https://evil.example\"></iframe>";

        String result = EgovBoardContentSanitizer.sanitize(html);

        assertThat(result)
                .doesNotContainIgnoringCase("script")
                .doesNotContainIgnoringCase("onclick")
                .doesNotContainIgnoringCase("onerror")
                .doesNotContainIgnoringCase("javascript:")
                .doesNotContainIgnoringCase("iframe")
                .contains("<p>본문</p>");

        // 이벤트 속성만 제거하고 업로드 이미지 경로는 유지
        assertThat(EgovBoardContentSanitizer.sanitize(
                "<img src=\"/cop/brd/ckeditor/x.png\" onerror=\"alert(3)\">"))
                .isEqualTo("<img src=\"/cop/brd/ckeditor/x.png\">");
    }

}
