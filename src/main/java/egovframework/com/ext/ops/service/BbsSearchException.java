package egovframework.com.ext.ops.service;

public class BbsSearchException extends RuntimeException {

    public BbsSearchException() {
        super("게시물 검색이 완료되지 않았습니다.");
    }

    public BbsSearchException(Throwable cause) {
        super("게시물 검색에 실패했습니다.", cause);
    }

}
