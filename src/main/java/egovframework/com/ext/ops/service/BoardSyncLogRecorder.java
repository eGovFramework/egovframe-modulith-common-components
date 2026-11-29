package egovframework.com.ext.ops.service;

import egovframework.com.cop.event.BoardEvent;
import egovframework.com.ext.ops.entity.BbsSyncLog;
import egovframework.com.ext.ops.repository.EgovBbsSyncLogRepository;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * BoardEvent 발행 시 검색엔진 연계 대기(P) 로그를 게시글과 같은 트랜잭션에 기록한다.
 * 색인은 커밋 후 BoardEventListener 가 비동기로 처리하고, 실패·유실분은 EgovBbsSyncRetryScheduler 가 재처리한다.
 */
@Service
public class BoardSyncLogRecorder {

    private final EgovBbsSyncLogRepository repository;
    private final EgovIdGnrService idgenService;

    public BoardSyncLogRecorder(
            EgovBbsSyncLogRepository repository,
            @Qualifier("egovBbsSyncLogIdGnrService") EgovIdGnrService idgenService) {
        this.repository = repository;
        this.idgenService = idgenService;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(BoardEvent event) {
        BbsSyncLog syncLog = new BbsSyncLog();
        syncLog.setSyncId(nextSyncId());
        syncLog.setNttId(event.getNttId());
        syncLog.setBbsId(event.getBbsId());
        syncLog.setSyncSttusCode("P"); // Pending
        syncLog.setRegistPnttm(new Date());
        repository.save(syncLog);
    }

    private String nextSyncId() {
        try {
            return idgenService.getNextStringId();
        } catch (FdlException e) {
            throw new IllegalStateException("검색엔진 연계 로그 ID 생성에 실패했습니다.", e);
        }
    }

}
