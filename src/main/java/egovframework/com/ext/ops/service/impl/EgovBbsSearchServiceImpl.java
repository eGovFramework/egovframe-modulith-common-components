package egovframework.com.ext.ops.service.impl;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;
import egovframework.com.ext.ConfigUtils;
import egovframework.com.ext.EgovSearchConfig;
import egovframework.com.ext.ops.service.BbsSearchException;
import egovframework.com.ext.ops.service.BoardVO;
import egovframework.com.ext.ops.service.BoardVectorVO;
import egovframework.com.ext.ops.service.EgovBbsSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.OpenSearchException;
import org.opensearch.client.opensearch._types.SortOrder;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service("opsEgovBbsSearchService")
@RequiredArgsConstructor
@Slf4j
public class EgovBbsSearchServiceImpl extends EgovAbstractServiceImpl implements EgovBbsSearchService, InitializingBean {

    private static final Map<String, String> SEARCH_FIELD_MAP;

    static {
        Map<String, String> map = new HashMap<>();
        map.put("1", "nttSj");
        map.put("2", "nttCn");
        map.put("3", "ntcrNm");
        SEARCH_FIELD_MAP = Collections.unmodifiableMap(map);
    }

    private final OpenSearchClient client;
    private final ConfigUtils configUtils;
    @Value("${opensearch.text.indexname}")
    public String textIndexName;
    @Value("${opensearch.vector.indexname}")
    public String vectorIndexName;
    @Value("${egov.textsearch.count}")
    private int textSearchCount;
    @Value("${egov.textsearch.page.size}")
    private int textSearchPageSize;
    @Value("${egov.vectorsearch.count}")
    private int vectorSearchCount;
    @Value("${egov.vectorsearch.page.size}")
    private int vectorSearchPageSize;
    private EmbeddingModel embeddingModel;

    @Override
    public void afterPropertiesSet() {
        EgovSearchConfig config = configUtils.loadConfig();
        if (config != null) {
            String modelPath = config.getModelPath();
            String tokenizerPath = config.getTokenizerPath();
            this.embeddingModel = new OnnxEmbeddingModel(modelPath, tokenizerPath, PoolingMode.MEAN);
        }
    }

    private <T> Page<T> executeSearch(String indexName, int searchCount, int pageSize,
                                      int pageIndex, SearchRequest.Builder builder, Class<T> responseType) {
        SearchRequest request = builder.index(indexName)
                .trackScores(true)
                .from(0)
                .size(searchCount)
                .sort(s -> s.score(f -> f.order(SortOrder.Desc)))
                .build();

        SearchResponse<T> searchResponse;
        try {
            searchResponse = client.search(request, responseType);
        } catch (IOException | OpenSearchException e) {
            log.error("OpenSearch 검색 실패: index={}", indexName, e);
            throw new BbsSearchException(e);
        }

        // OpenSearch는 일부 샤드가 실패하거나 시간이 초과돼도 검색 결과를 반환할 수 있다.
        int failedShards = searchResponse.shards().failed().intValue();
        if (searchResponse.timedOut() || failedShards > 0) {
            log.warn("OpenSearch 검색 미완료: index={}, timedOut={}, failedShards={}",
                    indexName, searchResponse.timedOut(), failedShards);
            throw new BbsSearchException();
        }

        List<T> searchResults = processSearchResults(searchResponse);
        return createPagedResult(searchResults, pageIndex, pageSize, searchCount, searchResponse.hits().total().value());
    }

    private <T> List<T> processSearchResults(SearchResponse<T> searchResponse) {
        return searchResponse.hits().hits().stream().map(hit -> {
            T result = hit.source();

            if (result instanceof BoardVO) {
                ((BoardVO) result).setScore(hit.score());
            } else if (result instanceof BoardVectorVO) {
                ((BoardVectorVO) result).setScore(hit.score());
            }

            return result;
        }).collect(Collectors.toList());
    }

    private <T> Page<T> createPagedResult(List<T> results, int pageIndex, int pageSize,
                                          int searchCount, long totalHits) {
        int pageNumber = pageIndex - 1;
        int start = pageNumber * pageSize;
        int end = Math.min(start + pageSize, results.size());

        // 시작 인덱스가 전체 결과 수보다 크면 빈 리스트 반환
        List<T> pageContent = start >= results.size() ?
                new ArrayList<>() : results.subList(start, end);

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("nttId").descending());
        return new PageImpl<>(pageContent, pageable, Math.min(totalHits, searchCount));
    }

    @Override
    public Page<BoardVO> textSearch(BoardVO boardVO) {
        SearchRequest.Builder builder = new SearchRequest.Builder();

        // 검색 조건 설정
        if (!ObjectUtils.isEmpty(boardVO.getSearchWrd())) {
            String field = SEARCH_FIELD_MAP.getOrDefault(boardVO.getSearchCnd(), "");

            if (!field.isEmpty()) {
                builder.query(q -> q.bool(b -> b
                        .must(m -> m.match(mt -> mt.field(field)
                                .query(FieldValue.of(boardVO.getSearchWrd()))
                                .analyzer("nori-analyzer")
                                .fuzziness("AUTO")))
                        .must(m -> m.match(mt -> mt.field("useAt")
                                .query(FieldValue.of("Y"))))
                ));
            }
        }

        return executeSearch(textIndexName, textSearchCount, textSearchPageSize,
                boardVO.getPageIndex(), builder, BoardVO.class);
    }

    @Override
    public Page<BoardVectorVO> vectorSearch(BoardVO boardVO) {
        if (embeddingModel == null) {
            log.warn("임베딩 모델 미적재(app.search-config-path 미설정), 벡터 검색 결과 없음");
            return createPagedResult(new ArrayList<>(), boardVO.getPageIndex(), vectorSearchPageSize, vectorSearchCount, 0);
        }

        SearchRequest.Builder builder = new SearchRequest.Builder();

        Embedding response = embeddingModel.embed(boardVO.getSearchWrd()).content();

        builder.query(q -> q.bool(b -> b
                .must(m -> m.knn(k -> k.field("bbsArticleVector")
                        .vector(response.vector())
                        .k(vectorSearchCount)))
                .must(m -> m.match(mt -> mt.field("useAt")
                        .query(FieldValue.of("Y"))))
        ));

        return executeSearch(vectorIndexName, vectorSearchCount, vectorSearchPageSize,
                boardVO.getPageIndex(), builder, BoardVectorVO.class);
    }

}
