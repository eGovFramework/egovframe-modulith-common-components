package egovframework.com.uss.olp.qri.service.impl;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.uss.olp.qim.api.QustnrIemQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoQueryApi;
import egovframework.com.uss.olp.qmc.api.QestnrInfoSort;
import egovframework.com.uss.olp.qri.entity.QQustnrRspnsResult;
import egovframework.com.uss.olp.qri.entity.QustnrRspnsResult;
import egovframework.com.uss.olp.qri.event.QustnrRspnsSubmittedEvent;
import egovframework.com.uss.olp.qri.repository.EgovQustnrRspnsResultRepository;
import egovframework.com.uss.olp.qri.service.*;
import egovframework.com.uss.olp.qri.util.EgovQustnrRspnsResultUtility;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("qriEgovQustnrRspnsResultService")
public class EgovQustnrRspnsResultServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrRspnsResultService {

    private final EgovQustnrRspnsResultRepository repository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final QestnrInfoQueryApi qestnrInfoQueryApi;
    private final QustnrIemQueryApi qustnrIemQueryApi;
    private final ApplicationEventPublisher eventPublisher;

    public EgovQustnrRspnsResultServiceImpl(
            EgovQustnrRspnsResultRepository repository,
            @Qualifier("qustnrRespondInfoIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            QestnrInfoQueryApi qestnrInfoQueryApi,
            QustnrIemQueryApi qustnrIemQueryApi,
            ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.qestnrInfoQueryApi = qestnrInfoQueryApi;
        this.qustnrIemQueryApi = qustnrIemQueryApi;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 응답 대상 설문지 목록. 설문지는 설문관리 모듈의 조회 API 로 가져온다.
     */
    @Override
    public Page<QustnrRspnsResultDTO> list(QustnrRspnsResultVO qustnrRspnsResultVO) {
        Pageable pageable = PageRequest.of(qustnrRspnsResultVO.getFirstIndex(), qustnrRspnsResultVO.getPageSize());
        return qestnrInfoQueryApi.search(qustnrRspnsResultVO.getSearchCondition(), qustnrRspnsResultVO.getSearchKeyword(),
                        pageable, QestnrInfoSort.QESTNR_ID_DESC)
                .map(qe -> new QustnrRspnsResultDTO(qe.qustnrTmplatId(), qe.qestnrId(), qe.qustnrSj(), qe.qustnrPurps(),
                        qe.qustnrWritingGuidanceCn(), qe.qustnrTrget(), qe.qustnrBgnde(), qe.qustnrEndde(),
                        qe.frstRegistPnttm(), qe.frstRegisterId(), qe.lastUpdtPnttm(), qe.lastUpdusrId(), qe.userNm(),
                        qe.qustnrTmplatTy(), qe.qustnrTrgetNm()));
    }

    @Override
    public boolean isOpen(QustnrRspnsResultVO qustnrRspnsResultVO) {
        return qestnrInfoQueryApi.isOpen(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId(),
                LocalDate.now());
    }

    @Transactional
    @Override
    public boolean insert(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo) {
        try {
            // 설문응답자 등록은 설문응답자 모듈이 동기 리스너로 같은 트랜잭션에서 처리
            eventPublisher.publishEvent(new QustnrRspnsSubmittedEvent(
                    qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId(),
                    qustnrRspnsResultVO.getSexdstnCode(), qustnrRspnsResultVO.getOccpTyCode(),
                    qustnrRspnsResultVO.getRespondNm(), userInfo.get("uniqId")));

            // 설문조사 저장
            String[] itemArray = qustnrRspnsResultVO.getQustnrItemList();
            for (String item : itemArray) {
                String[] itemList = item.split(",", 3);
                if ("1".equals(itemList[0])) {
                    qustnrRspnsResultVO.setQustnrRspnsResultId(idgenService.getNextStringId());
                    qustnrRspnsResultVO.setQustnrQesitmId(itemList[1]);
                    qustnrRspnsResultVO.setQustnrIemId(itemList[2]);
                    qustnrRspnsResultVO.setRespondAnswerCn("");
                } else {
                    qustnrRspnsResultVO.setQustnrRspnsResultId(idgenService.getNextStringId());
                    qustnrRspnsResultVO.setQustnrQesitmId(itemList[1]);
                    qustnrRspnsResultVO.setQustnrIemId("");
                    qustnrRspnsResultVO.setRespondAnswerCn(itemList[2]);
                }
                QustnrRspnsResult qustnrRspnsResult = EgovQustnrRspnsResultUtility.qustnrRspnsResultVOToEntity(qustnrRspnsResultVO);
                qustnrRspnsResult.setFrstRegistPnttm(LocalDateTime.now());
                qustnrRspnsResult.setFrstRegisterId(userInfo.get("uniqId"));
                qustnrRspnsResult.setLastUpdtPnttm(LocalDateTime.now());
                qustnrRspnsResult.setLastUpdusrId(userInfo.get("uniqId"));

                repository.save(qustnrRspnsResult);
            }
            return true;
        } catch (FdlException | ArrayIndexOutOfBoundsException e) {
            // 실패를 반환해도 동기 리스너가 저장한 응답자와 앞선 답변이 함께 롤백되어야 한다.
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }
    }

    /**
     * 객관식 통계. 항목은 설문항목 모듈의 조회 API 로 가져오고, 항목별·문항별 응답 수만 이 모듈에서 집계한다.
     */
    @Override
    public List<QustnrRspnsResultMCStatsDTO> qustnrRspnsResultMCStats(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);

        QQustnrRspnsResult qustnrRspnsResult = QQustnrRspnsResult.qustnrRspnsResult;
        Predicate byQestnr = qustnrRspnsResult.qustnrRspnsResultId.qustnrTmplatId.eq(qustnrRspnsResultVO.getQustnrTmplatId())
                .and(qustnrRspnsResult.qustnrRspnsResultId.qestnrId.eq(qustnrRspnsResultVO.getQestnrId()));

        Map<String, Long> countsByIem = count(qustnrRspnsResult.qustnrIemId, byQestnr);
        Map<String, Long> countsByQesitm = count(qustnrRspnsResult.qustnrRspnsResultId.qustnrQesitmId, byQestnr);

        return qustnrIemQueryApi.listByQestnr(qustnrRspnsResultVO.getQustnrTmplatId(), qustnrRspnsResultVO.getQestnrId())
                .stream()
                .map(qim -> {
                    long count = countsByIem.getOrDefault(qim.qustnrIemId(), 0L);
                    long total = countsByQesitm.getOrDefault(qim.qustnrQesitmId(), 0L);
                    long percent = total == 0 ? 0 : Math.round((100.0 * count) / total);
                    return new QustnrRspnsResultMCStatsDTO(qim.qustnrTmplatId(), qim.qestnrId(), qim.qustnrQesitmId(),
                            qim.qustnrIemId(), qim.iemCn() != null ? qim.iemCn() : "", count, percent);
                })
                .collect(Collectors.toList());
    }

    private Map<String, Long> count(StringPath key, Predicate where) {
        QQustnrRspnsResult qustnrRspnsResult = QQustnrRspnsResult.qustnrRspnsResult;
        NumberExpression<Long> count = qustnrRspnsResult.count();
        Map<String, Long> counts = new HashMap<>();
        for (Tuple tuple : queryFactory.select(key, count).from(qustnrRspnsResult).where(where).groupBy(key).fetch()) {
            if (tuple.get(key) != null) {
                counts.put(tuple.get(key), tuple.get(count));
            }
        }
        return counts;
    }

    @Override
    public List<QustnrRspnsResultESStatsDTO> qustnrRspnsResultESStats(QustnrRspnsResultVO qustnrRspnsResultVO, Map<String, String> userInfo) {
        assertAuthenticated(userInfo);
        QQustnrRspnsResult qustnrRspnsResult = QQustnrRspnsResult.qustnrRspnsResult;

        List<QustnrRspnsResult> results = queryFactory
                .select(qustnrRspnsResult)
                .from(qustnrRspnsResult)
                .where(qustnrRspnsResult.qustnrRspnsResultId.qustnrTmplatId.eq(qustnrRspnsResultVO.getQustnrTmplatId())
                        .and(qustnrRspnsResult.qustnrRspnsResultId.qestnrId.eq(qustnrRspnsResultVO.getQestnrId()))
                        .and(qustnrRspnsResult.qustnrIemId.isNull().or(qustnrRspnsResult.qustnrIemId.eq(""))))
                .fetch();

        List<QustnrRspnsResultESStatsDTO> content = results.stream().map(qrr -> {
            return new QustnrRspnsResultESStatsDTO(
                    qrr.getQustnrRspnsResultId().getQustnrTmplatId(),
                    qrr.getQustnrRspnsResultId().getQestnrId(),
                    qrr.getQustnrRspnsResultId().getQustnrQesitmId(),
                    qrr.getQustnrIemId(),
                    qrr.getRespondAnswerCn(),
                    qrr.getEtcAnswerCn(),
                    null // 통계는 모든 사용자에게 공개되므로 응답자명은 내려보내지 않는다.
            );
        }).collect(Collectors.toList());
        return content;
    }

    /**
     * 통계 조회는 로그인한 모든 사용자에게 허용한다. (화면별 접근은 URL 권한으로 제어)
     */
    private void assertAuthenticated(Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
    }

}
