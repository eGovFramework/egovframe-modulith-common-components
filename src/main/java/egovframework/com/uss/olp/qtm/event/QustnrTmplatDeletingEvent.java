package egovframework.com.uss.olp.qtm.event;

/**
 * 설문템플릿 삭제 직전에 발행하는 이벤트.
 * FK(NO ACTION) 때문에 하위 데이터가 먼저 지워져야 하므로, 구독자는 발행 트랜잭션 안에서
 * 동기(@EventListener)로 처리한다. 설문관리 모듈은 이 템플릿의 설문지를 삭제한다.
 */
public record QustnrTmplatDeletingEvent(String qustnrTmplatId) {
}
