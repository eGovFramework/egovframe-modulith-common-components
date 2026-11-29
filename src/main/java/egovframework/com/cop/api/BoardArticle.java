package egovframework.com.cop.api;

/**
 * 검색 색인용 게시글. 작성자명과 게시판 정보를 함께 담고, 일자는 yyyy-MM-dd 형식(없으면 빈 문자열)으로 담는다.
 *
 * @param frstRegisterNm 작성자명 (사용자가 없으면 게시자명)
 */
public record BoardArticle(Long nttId, String bbsId, String nttNo, String nttSj, String nttCn, String answerAt,
                           String parntscttNo, String answerLc, String sortOrdr, String rdcnt, String useAt,
                           String ntceBgnde, String ntceEndde, String ntcrId, String ntcrNm, String password,
                           String atchFileId, String noticeAt, String sjBoldAt, String secretAt,
                           String frstRegistPnttm, String frstRegisterId, String frstRegisterNm,
                           String lastUpdtPnttm, String lastUpdusrId, String bbsNm, String bbsIntrcn,
                           String bbsTyCode, String replyPosblAt, String fileAtchPosblAt,
                           Integer atchPosblFileNumber) {
}
