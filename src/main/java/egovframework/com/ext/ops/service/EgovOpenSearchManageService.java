package egovframework.com.ext.ops.service;

import java.io.IOException;
import java.util.Date;

public interface EgovOpenSearchManageService {

    void createTextIndex() throws IOException;

    void createVectorIndex() throws IOException;

    /**
     * 게시글 전체를 텍스트 인덱스에 적재한다.
     */
    IndexingResult insertTotalData();

    /**
     * 게시글 전체를 임베딩 값과 함께 벡터 인덱스에 적재한다.
     */
    IndexingResult insertTotalVectorData();

    void deleteIndex(String indexName) throws IOException;

    void reprocessFailedSync(String syncSttusCode);

    /**
     * 등록일시가 [from, to] 구간인 동기화 로그만 재처리한다.
     */
    void reprocessSyncLogsRegisteredBetween(String syncSttusCode, Date from, Date to);

}
