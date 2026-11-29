package egovframework.com.uss.olp.qmc.service.impl;

import egovframework.com.uss.olp.qmc.entity.QestnrInfo;
import egovframework.com.uss.olp.qmc.event.QestnrInfoDeletingEvent;
import egovframework.com.uss.olp.qmc.repository.EgovQestnrInfoRepository;
import egovframework.com.uss.olp.qtm.event.QustnrTmplatDeletingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문템플릿 삭제 시 해당 템플릿의 설문지를 삭제한다.
 * 설문지마다 QestnrInfoDeletingEvent 를 먼저 발행해 하위(문항, 응답자) 모듈이 정리하게 한다.
 */
@Component("qmcQustnrTmplatDeletingEventListener")
@RequiredArgsConstructor
public class QustnrTmplatDeletingEventListener {

    private final EgovQestnrInfoRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QustnrTmplatDeletingEvent event) {
        for (QestnrInfo qestnrInfo : repository.findByQestnrInfoIdQustnrTmplatId(event.qustnrTmplatId())) {
            eventPublisher.publishEvent(new QestnrInfoDeletingEvent(
                    qestnrInfo.getQestnrInfoId().getQustnrTmplatId(), qestnrInfo.getQestnrInfoId().getQestnrId()));
            repository.delete(qestnrInfo);
        }
    }

}
