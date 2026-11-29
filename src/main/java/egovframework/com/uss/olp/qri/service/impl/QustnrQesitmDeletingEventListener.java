package egovframework.com.uss.olp.qri.service.impl;

import egovframework.com.uss.olp.qqm.event.QustnrQesitmDeletingEvent;
import egovframework.com.uss.olp.qri.repository.EgovQustnrRspnsResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문문항 삭제 시 해당 문항의 응답결과를 삭제한다.
 */
@Component("qriQustnrQesitmDeletingEventListener")
@RequiredArgsConstructor
public class QustnrQesitmDeletingEventListener {

    private final EgovQustnrRspnsResultRepository repository;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QustnrQesitmDeletingEvent event) {
        repository.deleteByQustnrRspnsResultIdQustnrTmplatIdAndQustnrRspnsResultIdQestnrIdAndQustnrRspnsResultIdQustnrQesitmId(
                event.qustnrTmplatId(), event.qestnrId(), event.qustnrQesitmId());
    }

}
