package egovframework.com.uss.olp.qmc.util;

import egovframework.com.uss.olp.qmc.entity.QestnrInfo;
import egovframework.com.uss.olp.qmc.entity.QestnrInfoId;
import egovframework.com.uss.olp.qmc.service.QestnrInfoVO;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

@UtilityClass
public class EgovQestnrInfoUtility {

    public static QestnrInfoVO quesnrInfoEntityToVO(QestnrInfo qestnrInfo) {
        QestnrInfoVO qestnrInfoVO = new QestnrInfoVO();
        BeanUtils.copyProperties(qestnrInfo, qestnrInfoVO);
        qestnrInfoVO.setQustnrTmplatId(qestnrInfo.getQestnrInfoId().getQustnrTmplatId());
        qestnrInfoVO.setQestnrId(qestnrInfo.getQestnrInfoId().getQestnrId());
        return qestnrInfoVO;
    }

    public static QestnrInfo qestnrInfoVOToEntiry(QestnrInfoVO qestnrInfoVO) {
        QestnrInfoId qestnrInfoId = new QestnrInfoId();
        qestnrInfoId.setQustnrTmplatId(qestnrInfoVO.getQustnrTmplatId());
        qestnrInfoId.setQestnrId(qestnrInfoVO.getQestnrId());

        QestnrInfo qestnrInfo = new QestnrInfo();
        BeanUtils.copyProperties(qestnrInfoVO, qestnrInfo);
        qestnrInfo.setQestnrInfoId(qestnrInfoId);
        return qestnrInfo;
    }

}
