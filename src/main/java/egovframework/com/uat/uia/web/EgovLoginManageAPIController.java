package egovframework.com.uat.uia.web;

import egovframework.com.uat.uia.security.LoginIpRestrictedException;
import egovframework.com.uat.uia.service.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Locale;

/**
 * 보안 설정(application.yml 의 org.egovframe.security)의 로그인 실패·접근 거부·세션 만료 이동 URL 처리
 */
@Controller("uiaEgovLoginManageAPIController")
@RequestMapping("/uat/uia")
@RequiredArgsConstructor
public class EgovLoginManageAPIController {

    private final MessageSource messageSource;

    @Value("${egov.login.lockCount:5}")
    private String lockCount;

    @RequestMapping(value = "/loginFailure", method = {RequestMethod.GET, RequestMethod.POST})
    public String loginFailure(HttpServletRequest request, Model model) {
        model.addAttribute("loginVO", new LoginVO());
        model.addAttribute("loginError", true);
        model.addAttribute("loginErrorMessage", loginProtectionMessage(request));
        return "uat/uia/login";
    }

    /**
     * 접속 IP 제한·계정 잠금으로 거부된 로그인은 사유를 안내한다. 그 외 실패는 원인과 무관한 일반 메시지(화면 기본값)를 쓴다.
     */
    private String loginProtectionMessage(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object exception = session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        Locale locale = LocaleContextHolder.getLocale();
        if (exception instanceof LoginIpRestrictedException) {
            return messageSource.getMessage("fail.common.login.ip", null, locale);
        }
        if (exception instanceof LockedException) {
            return messageSource.getMessage("fail.common.loginIncorrect", new Object[]{lockCount}, locale);
        }
        return null;
    }

    @RequestMapping(value = "/accessDenied", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseStatus(HttpStatus.FORBIDDEN) // EgovAccessDeniedHandler forward 대상: 거부 화면을 403 으로 응답
    public String accessDenied(Model model) {
        model.addAttribute("pathCode", "1");
        return "uat/uia/forbidden";
    }

    @RequestMapping(value = "/consurentExpired", method = {RequestMethod.GET, RequestMethod.POST})
    public String consurentExpired(Model model) {
        model.addAttribute("loginVO", new LoginVO());
        model.addAttribute("loginError", true);
        return "uat/uia/login";
    }

    @RequestMapping(value = "/defaultTarget", method = {RequestMethod.GET, RequestMethod.POST})
    public String defaultTarget() {
        return "redirect:/";
    }

    @RequestMapping(value = "/csrfAccessDenied", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseStatus(HttpStatus.FORBIDDEN) // EgovAccessDeniedHandler forward 대상: 거부 화면을 403 으로 응답
    public String csrfAccessDenied(Model model) {
        model.addAttribute("pathCode", "1");
        return "uat/uia/forbidden";
    }

}
