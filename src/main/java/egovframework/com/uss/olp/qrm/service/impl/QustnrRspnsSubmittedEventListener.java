package egovframework.com.uss.olp.qrm.service.impl;

import egovframework.com.uss.olp.qri.event.QustnrRspnsSubmittedEvent;
import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfo;
import egovframework.com.uss.olp.qrm.entity.QustnrRespondInfoId;
import egovframework.com.uss.olp.qrm.repository.EgovQustnrRespondInfoRepository;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 설문 응답 제출 시 응답자를 등록한다.
 * 실패하면 예외를 던져 응답결과 저장까지 함께 롤백되게 한다.
 */
@Component("qrmQustnrRspnsSubmittedEventListener")
public class QustnrRspnsSubmittedEventListener {

    private final EgovQustnrRespondInfoRepository repository;
    private final EgovIdGnrService idgenService;

    public QustnrRspnsSubmittedEventListener(
            EgovQustnrRespondInfoRepository repository,
            @Qualifier("qustnrRespondManageIdGnrService") EgovIdGnrService idgenService) {
        this.repository = repository;
        this.idgenService = idgenService;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QustnrRspnsSubmittedEvent event) {
        QustnrRespondInfoId qustnrRespondInfoId = new QustnrRespondInfoId();
        qustnrRespondInfoId.setQustnrTmplatId(event.qustnrTmplatId());
        qustnrRespondInfoId.setQestnrId(event.qestnrId());
        qustnrRespondInfoId.setQustnrRespondId(nextRespondId());

        LocalDateTime now = LocalDateTime.now();
        QustnrRespondInfo qustnrRespondInfo = new QustnrRespondInfo();
        qustnrRespondInfo.setQustnrRespondInfoId(qustnrRespondInfoId);
        qustnrRespondInfo.setSexdstnCode(event.sexdstnCode());
        qustnrRespondInfo.setOccpTyCode(event.occpTyCode());
        qustnrRespondInfo.setRespondNm(event.respondNm());
        qustnrRespondInfo.setFrstRegistPnttm(now);
        qustnrRespondInfo.setFrstRegisterId(event.registerId());
        qustnrRespondInfo.setLastUpdtPnttm(now);
        qustnrRespondInfo.setLastUpdusrId(event.registerId());

        repository.save(qustnrRespondInfo);
    }

    private String nextRespondId() {
        try {
            return idgenService.getNextStringId();
        } catch (FdlException e) {
            throw new IllegalStateException("설문응답자 ID 생성에 실패했습니다.", e);
        }
    }

}
