package egovframework.com.uss.olp.qim.service.impl;

import egovframework.com.uss.olp.qim.repository.EgovQusntrItemRepository;
import egovframework.com.uss.olp.qqm.event.QustnrQesitmDeletingEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문문항 삭제 시 해당 문항의 항목을 삭제한다.
 */
@Component("qimQustnrQesitmDeletingEventListener")
@RequiredArgsConstructor
public class QustnrQesitmDeletingEventListener {

    private final EgovQusntrItemRepository repository;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(QustnrQesitmDeletingEvent event) {
        repository.deleteByQustnrIemIdQustnrTmplatIdAndQustnrIemIdQestnrIdAndQustnrIemIdQustnrQesitmId(
                event.qustnrTmplatId(), event.qestnrId(), event.qustnrQesitmId());
    }

}
