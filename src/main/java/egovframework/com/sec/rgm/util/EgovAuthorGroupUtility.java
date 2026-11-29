package egovframework.com.sec.rgm.util;

import egovframework.com.sec.rgm.entity.Emplyrscrtyestbs;
import egovframework.com.sec.rgm.service.AuthorGroupVO;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

@UtilityClass
public class EgovAuthorGroupUtility {

    public static AuthorGroupVO authorGroupEntityToVO(Emplyrscrtyestbs emplyrscrtyestbs) {
        AuthorGroupVO authorGroupVO = new AuthorGroupVO();
        BeanUtils.copyProperties(emplyrscrtyestbs, authorGroupVO);
        return authorGroupVO;
    }

    public static Emplyrscrtyestbs authorGroupVOToEntity(AuthorGroupVO authorGroupVO) {
        Emplyrscrtyestbs emplyrscrtyestbs = new Emplyrscrtyestbs();
        BeanUtils.copyProperties(authorGroupVO, emplyrscrtyestbs);
        return emplyrscrtyestbs;
    }

}
