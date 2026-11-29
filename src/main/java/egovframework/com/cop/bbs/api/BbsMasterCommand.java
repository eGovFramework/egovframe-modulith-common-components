package egovframework.com.cop.bbs.api;

/**
 * 게시판 등록·수정 요청
 *
 * @param bbsOption 1: 옵션 없음, 2: 답글, 3: 만족도 (그 외: 답글·만족도 모두 미사용)
 */
public record BbsMasterCommand(String bbsId, String bbsNm, String bbsIntrcn, String bbsTyCode, String replyPosblAt,
                               String fileAtchPosblAt, Integer atchPosblFileNumber, Long atchPosblFileSize,
                               String useAt, String tmplatId, String cmmntyId, String blogId, String blogAt,
                               String bbsOption) {
}
