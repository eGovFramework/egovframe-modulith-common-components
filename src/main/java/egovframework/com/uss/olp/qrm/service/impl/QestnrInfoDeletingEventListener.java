package egovframework.com.uss.olp.qrm.service.impl;

import egovframework.com.uss.olp.qmc.event.QestnrInfoDeletingEvent;
import egovframework.com.uss.olp.qrm.repository.EgovQustnrRespondInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문지 삭제 시 해당 설문지의 응답자를 삭제한다.
 */
@Component("qrmQestnrInfoDeletingEventListener")
@RequiredArgsConstructor
public class QestnrInfoDeletingEventListener {

    private final EgovQustnrRespondInfoRepository repository;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QestnrInfoDeletingEvent event) {
        repository.deleteByQustnrRespondInfoIdQustnrTmplatIdAndQustnrRespondInfoIdQestnrId(
                event.qustnrTmplatId(), event.qestnrId());
    }

}
