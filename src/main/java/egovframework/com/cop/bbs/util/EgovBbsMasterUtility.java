package egovframework.com.cop.bbs.util;

import egovframework.com.cop.bbs.api.BbsMasterOptnVO;
import egovframework.com.cop.bbs.entity.BbsMasterOptn;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

@UtilityClass
public class EgovBbsMasterUtility {

    public static BbsMasterOptn bbsMasterOptnVOEntity(BbsMasterOptnVO bbsMasterOptnVO) {
        BbsMasterOptn bbsMaster = new BbsMasterOptn();
        BeanUtils.copyProperties(bbsMasterOptnVO, bbsMaster);
        return bbsMaster;
    }

}
