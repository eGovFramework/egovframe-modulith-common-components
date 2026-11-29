package egovframework.com.uss.olp.qqm.service.impl;

import egovframework.com.uss.olp.qmc.event.QestnrInfoDeletingEvent;
import egovframework.com.uss.olp.qqm.entity.QustnrQesitm;
import egovframework.com.uss.olp.qqm.event.QustnrQesitmDeletingEvent;
import egovframework.com.uss.olp.qqm.repository.EgovQustnrQesitmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문지 삭제 시 해당 설문지의 문항을 삭제한다.
 * 문항마다 QustnrQesitmDeletingEvent 를 먼저 발행해 하위(항목, 응답결과) 모듈이 정리하게 한다.
 */
@Component("qqmQestnrInfoDeletingEventListener")
@RequiredArgsConstructor
public class QestnrInfoDeletingEventListener {

    private final EgovQustnrQesitmRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QestnrInfoDeletingEvent event) {
        for (QustnrQesitm qustnrQesitm : repository.findByQustnrQesitmIdQustnrTmplatIdAndQustnrQesitmIdQestnrId(
                event.qustnrTmplatId(), event.qestnrId())) {
            eventPublisher.publishEvent(new QustnrQesitmDeletingEvent(event.qustnrTmplatId(), event.qestnrId(),
                    qustnrQesitm.getQustnrQesitmId().getQustnrQesitmId()));
            repository.delete(qustnrQesitm);
        }
    }

}
