package egovframework.com.uss.olp.qmc.event;

/**
 * 설문지 삭제 직전에 발행하는 이벤트.
 * 구독자는 발행 트랜잭션 안에서 동기(@EventListener)로 처리한다.
 * 설문문항 모듈은 문항을, 설문응답자 모듈은 응답자를 삭제한다.
 */
public record QestnrInfoDeletingEvent(String qustnrTmplatId, String qestnrId) {
}
