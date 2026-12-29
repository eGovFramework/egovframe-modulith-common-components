package egovframework.com.ext.ops.service;

public class BbsSearchException extends RuntimeException {

    public BbsSearchException(Throwable cause) {
        super("게시물 검색에 실패했습니다.", cause);
    }

}
