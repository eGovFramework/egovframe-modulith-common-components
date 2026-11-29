package egovframework.com.uat.uia.web;

import egovframework.com.uat.uia.entity.UserMaster;
import egovframework.com.uat.uia.repository.EgovUserMasterRepository;
import egovframework.com.uat.uia.service.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@Controller("uiaEgovLoginManageController")
@RequestMapping("/uat/uia")
@RequiredArgsConstructor
public class EgovLoginManageController {

    private final EgovUserMasterRepository userMasterRepository;

    @RequestMapping(value = "/loginView", method = {RequestMethod.GET, RequestMethod.POST})
    public String loginView(Model model) {
        LoginVO loginVO = new LoginVO();
        model.addAttribute("loginVO", loginVO);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "uat/uia/login";
        }

        String userNm = userMasterRepository.findById(authentication.getName())
                .map(UserMaster::getUserNm)
                .orElse("");
        loginVO.setUserInfo(userNm + "(" + authentication.getName() + ")");
        return "uat/uia/content";
    }

    @RequestMapping(value = "/loginForbidden", method = {RequestMethod.GET, RequestMethod.POST})
    public String loginForbidden(@RequestParam(value = "pathCode", required = false, defaultValue = "1") String pathCode, Model model) {
        model.addAttribute("pathCode", pathCode.matches("[1-6]") ? pathCode : "1");
        return "uat/uia/forbidden";
    }

}
