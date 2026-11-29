package egovframework.com.uss.olp.qri.util;

import egovframework.com.uss.olp.qri.entity.QustnrRspnsResult;
import egovframework.com.uss.olp.qri.entity.QustnrRspnsResultId;
import egovframework.com.uss.olp.qri.service.QustnrRspnsResultVO;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

@UtilityClass
public class EgovQustnrRspnsResultUtility {

    public static QustnrRspnsResultVO qustnrRspnsResultEntityToVO(QustnrRspnsResult qustnrRspnsResult) {
        QustnrRspnsResultVO qustnrRspnsResultVO = new QustnrRspnsResultVO();
        BeanUtils.copyProperties(qustnrRspnsResult, qustnrRspnsResultVO);
        qustnrRspnsResultVO.setQustnrTmplatId(qustnrRspnsResult.getQustnrRspnsResultId().getQustnrTmplatId());
        qustnrRspnsResultVO.setQestnrId(qustnrRspnsResult.getQustnrRspnsResultId().getQestnrId());
        qustnrRspnsResultVO.setQustnrQesitmId(qustnrRspnsResult.getQustnrRspnsResultId().getQustnrQesitmId());
        qustnrRspnsResultVO.setQustnrRspnsResultId(qustnrRspnsResult.getQustnrRspnsResultId().getQustnrRspnsResultId());
        return qustnrRspnsResultVO;
    }

    public static QustnrRspnsResult qustnrRspnsResultVOToEntity(QustnrRspnsResultVO qustnrRspnsResultVO) {
        QustnrRspnsResultId qustnrRspnsResultId = new QustnrRspnsResultId();
        qustnrRspnsResultId.setQustnrTmplatId(qustnrRspnsResultVO.getQustnrTmplatId());
        qustnrRspnsResultId.setQestnrId(qustnrRspnsResultVO.getQestnrId());
        qustnrRspnsResultId.setQustnrQesitmId(qustnrRspnsResultVO.getQustnrQesitmId());
        qustnrRspnsResultId.setQustnrRspnsResultId(qustnrRspnsResultVO.getQustnrRspnsResultId());

        QustnrRspnsResult qustnrRspnsResult = new QustnrRspnsResult();
        BeanUtils.copyProperties(qustnrRspnsResultVO, qustnrRspnsResult);
        qustnrRspnsResult.setQustnrRspnsResultId(qustnrRspnsResultId);
        return qustnrRspnsResult;
    }

}
