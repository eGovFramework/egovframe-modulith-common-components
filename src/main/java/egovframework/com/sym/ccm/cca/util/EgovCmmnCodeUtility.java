package egovframework.com.sym.ccm.cca.util;

import egovframework.com.sym.ccm.cca.entity.CmmnCode;
import egovframework.com.sym.ccm.cca.service.CmmnCodeVO;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

@UtilityClass
public class EgovCmmnCodeUtility {

    public static CmmnCodeVO cmmnCodeAllEntityToVO(CmmnCode cmmnCode) {
        CmmnCodeVO cmmnCodeVO = new CmmnCodeVO();
        cmmnCodeVO.setCodeId(cmmnCode.getCodeId());
        cmmnCodeVO.setCodeIdNm(cmmnCode.getCodeIdNm());
        cmmnCodeVO.setCodeIdDc(cmmnCode.getCodeIdDc());
        cmmnCodeVO.setUseAt(cmmnCode.getUseAt());
        cmmnCodeVO.setClCode(cmmnCode.getClCode());
        cmmnCodeVO.setFrstRegistPnttm(cmmnCode.getFrstRegistPnttm());
        cmmnCodeVO.setFrstRegisterId(cmmnCode.getFrstRegisterId());
        cmmnCodeVO.setLastUpdtPnttm(cmmnCode.getLastUpdtPnttm());
        cmmnCodeVO.setLastUpdusrId(cmmnCode.getLastUpdusrId());
        return cmmnCodeVO;
    }

    public static CmmnCodeVO cmmnCodeEntityToVO(CmmnCode cmmnCode) {
        CmmnCodeVO cmmnCodeVO = new CmmnCodeVO();
        BeanUtils.copyProperties(cmmnCode, cmmnCodeVO);
        return cmmnCodeVO;
    }

    public static CmmnCode cmmnCodeVOToEntity(CmmnCodeVO cmmnCodeVO) {
        CmmnCode cmmnCode = new CmmnCode();
        BeanUtils.copyProperties(cmmnCodeVO, cmmnCode);
        return cmmnCode;
    }

}
