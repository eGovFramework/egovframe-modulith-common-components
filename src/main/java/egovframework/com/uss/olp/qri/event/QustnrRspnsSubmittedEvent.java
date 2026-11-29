package egovframework.com.uss.olp.qri.event;

/**
 * 설문 응답 제출 시 발행하는 이벤트.
 * 응답자 정보와 응답결과가 함께 저장되어야 하므로, 구독자는 발행 트랜잭션 안에서
 * 동기(@EventListener)로 처리한다. 설문응답자 모듈은 응답자를 등록한다.
 */
public record QustnrRspnsSubmittedEvent(String qustnrTmplatId, String qestnrId, String sexdstnCode,
                                        String occpTyCode, String respondNm, String registerId) {
}
