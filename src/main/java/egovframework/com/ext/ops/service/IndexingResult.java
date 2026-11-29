package egovframework.com.ext.ops.service;

import java.util.List;

/**
 * OpenSearch 일괄 적재 결과
 *
 * @param total     적재 대상 게시글 수
 * @param indexed   색인 성공 건수
 * @param failed    색인 실패 건수
 * @param failedIds 실패한 게시글ID (최대 {@link #MAX_FAILED_IDS} 건)
 */
public record IndexingResult(long total, int indexed, int failed, List<Long> failedIds) {

    public static final int MAX_FAILED_IDS = 100;

    public boolean hasFailure() {
        return failed > 0;
    }

}
