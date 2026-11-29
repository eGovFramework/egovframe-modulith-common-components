package egovframework.com.uss.olp.qqm.event;

/**
 * 설문문항 삭제 직전에 발행하는 이벤트.
 * 구독자는 발행 트랜잭션 안에서 동기(@EventListener)로 처리한다.
 * 설문항목 모듈은 항목을, 응답결과 모듈은 응답결과를 삭제한다.
 */
public record QustnrQesitmDeletingEvent(String qustnrTmplatId, String qestnrId, String qustnrQesitmId) {
}
