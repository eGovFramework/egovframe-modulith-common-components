package egovframework.com.sym.ccm.cde.util;

import egovframework.com.sym.ccm.cde.entity.CmmnDetailCode;
import egovframework.com.sym.ccm.cde.entity.CmmnDetailCodeId;
import egovframework.com.sym.ccm.cde.service.CmmnDetailCodeVO;
import lombok.experimental.UtilityClass;

@UtilityClass
public class EgovCmmnDetailCodeUtility {

    public static CmmnDetailCodeVO entityToVO(CmmnDetailCode cmmnDetailCode) {
        CmmnDetailCodeVO cmmnDetailCodeVO = new CmmnDetailCodeVO();
        cmmnDetailCodeVO.setCodeId(cmmnDetailCode.getCmmnDetailCodeId().getCodeId());
        cmmnDetailCodeVO.setCode(cmmnDetailCode.getCmmnDetailCodeId().getCode());
        cmmnDetailCodeVO.setCodeNm(cmmnDetailCode.getCodeNm());
        cmmnDetailCodeVO.setCodeDc(cmmnDetailCode.getCodeDc());
        cmmnDetailCodeVO.setUseAt(cmmnDetailCode.getUseAt());
        cmmnDetailCodeVO.setFrstRegistPnttm(cmmnDetailCode.getFrstRegistPnttm());
        cmmnDetailCodeVO.setFrstRegisterId(cmmnDetailCode.getFrstRegisterId());
        cmmnDetailCodeVO.setLastUpdtPnttm(cmmnDetailCode.getLastUpdtPnttm());
        cmmnDetailCodeVO.setLastUpdusrId(cmmnDetailCode.getLastUpdusrId());
        return cmmnDetailCodeVO;
    }

    public static CmmnDetailCode vOToEntity(CmmnDetailCodeVO cmmnDetailCodeVO) {
        CmmnDetailCodeId cmmnDetailCodeId = new CmmnDetailCodeId();
        cmmnDetailCodeId.setCodeId(cmmnDetailCodeVO.getCodeId());
        cmmnDetailCodeId.setCode(cmmnDetailCodeVO.getCode());

        CmmnDetailCode cmmnDetailCode = new CmmnDetailCode();
        cmmnDetailCode.setCmmnDetailCodeId(cmmnDetailCodeId);
        cmmnDetailCode.setCodeNm(cmmnDetailCodeVO.getCodeNm());
        cmmnDetailCode.setCodeDc(cmmnDetailCodeVO.getCodeDc());
        cmmnDetailCode.setUseAt(cmmnDetailCodeVO.getUseAt());
        cmmnDetailCode.setFrstRegistPnttm(cmmnDetailCodeVO.getFrstRegistPnttm());
        cmmnDetailCode.setFrstRegisterId(cmmnDetailCodeVO.getFrstRegisterId());
        cmmnDetailCode.setLastUpdtPnttm(cmmnDetailCodeVO.getLastUpdtPnttm());
        cmmnDetailCode.setLastUpdusrId(cmmnDetailCodeVO.getLastUpdusrId());
        return cmmnDetailCode;
    }

}
