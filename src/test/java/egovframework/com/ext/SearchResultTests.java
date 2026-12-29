package egovframework.com.ext;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import egovframework.com.cmm.config.EgovModulithCommon;
import egovframework.com.cmm.web.EgovModulithExceptionHandler;
import egovframework.com.ext.ops.service.BoardVO;
import egovframework.com.ext.ops.service.BoardVectorVO;
import egovframework.com.ext.ops.service.impl.EgovBbsSearchServiceImpl;
import egovframework.com.ext.ops.web.EgovBbsSearchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.ErrorResponse;
import org.opensearch.client.opensearch._types.OpenSearchException;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.opensearch.client.opensearch.core.search.TotalHitsRelation;
import org.springframework.context.MessageSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchResultTests {

    private final OpenSearchClient client = mock(OpenSearchClient.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        EgovBbsSearchServiceImpl service = new EgovBbsSearchServiceImpl(client, new ConfigUtils());
        service.textIndexName = "text";
        service.vectorIndexName = "vector";
        setField(service, "textSearchCount", 100);
        setField(service, "vectorSearchCount", 100);
        setField(service, "textSearchPageSize", 10);
        setField(service, "vectorSearchPageSize", 10);
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed("test")).thenReturn(Response.from(Embedding.from(new float[]{1.0f})));
        setField(service, "embeddingModel", model);

        MessageSource messages = new EgovModulithCommon().messageSource();
        EgovBbsSearchController controller = new EgovBbsSearchController(service, messages);
        setField(controller, "textSearchPageSize", 10);
        setField(controller, "vectorSearchPageSize", 10);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new EgovModulithExceptionHandler(messages)).build();
    }

    @Test
    void textSearchConnectionFailureIsNotAnEmptyPage() throws Exception {
        when(client.search(any(SearchRequest.class), eq(BoardVO.class)))
                .thenThrow(new IOException("internal-host unreachable"));

        expectSearchFailure("/ext/ops/textSearchResult");
    }

    @Test
    void vectorSearchBackendFailureIsNotAnEmptyPage() throws Exception {
        ErrorResponse error = ErrorResponse.of(r -> r.status(503)
                .error(e -> e.type("search_phase_execution_exception").reason("internal-host unavailable")));
        when(client.search(any(SearchRequest.class), eq(BoardVectorVO.class)))
                .thenThrow(new OpenSearchException(error));

        expectSearchFailure("/ext/ops/vectorSearchResult");
    }

    @Test
    void missingIndexReturnsLocalizedServiceUnavailable() throws Exception {
        ErrorResponse error = ErrorResponse.of(r -> r.status(404)
                .error(e -> e.type("index_not_found_exception").reason("internal-host index missing")));
        when(client.search(any(SearchRequest.class), eq(BoardVO.class)))
                .thenThrow(new OpenSearchException(error));

        mockMvc.perform(post("/ext/ops/textSearchResult").param("searchCnd", "1")
                        .param("searchWrd", "test").locale(Locale.ENGLISH))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("An error occurred during the search."))
                .andExpect(content().string(not(containsString("internal-host"))));
    }

    @ParameterizedTest
    @CsvSource({"true, 0", "false, 1"})
    void incompleteSearchIsRejectedAndNextRequestRecovers(boolean timedOut, int failed) throws Exception {
        BoardVO text = new BoardVO();
        text.setNttSj("test title");
        BoardVectorVO vector = new BoardVectorVO();
        vector.setNttSj("test title");
        checkRecovery("/ext/ops/textSearchResult", "bbsTextSearchList", BoardVO.class, text, timedOut, failed);
        checkRecovery("/ext/ops/vectorSearchResult", "bbsVectorSearchList", BoardVectorVO.class, vector, timedOut, failed);
    }

    private <T> void checkRecovery(String path, String listKey, Class<T> type, T source,
                                   boolean timedOut, int failed) throws Exception {
        Hit<T> hit = Hit.<T>of(h -> h.index("board").id("1").score(1.0).source(source));
        when(client.search(any(SearchRequest.class), eq(type)))
                .thenReturn(response(timedOut, failed, timedOut ? List.of() : List.of(hit)))
                .thenReturn(response(false, 0, List.of(hit)));

        expectSearchFailure(path);
        mockMvc.perform(post(path).param("searchWrd", "test").param("searchCnd", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$." + listKey + "[0].nttSj").value("test title"))
                .andExpect(jsonPath("$." + listKey + "[0].score").value(1.0))
                .andExpect(jsonPath("$.pagination").isString());
    }

    private void expectSearchFailure(String path) throws Exception {
        mockMvc.perform(post(path).param("searchWrd", "test").param("searchCnd", "1").locale(Locale.KOREAN))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("검색 중 오류가 발생하였습니다."))
                .andExpect(jsonPath("$.bbsTextSearchList").doesNotExist())
                .andExpect(jsonPath("$.bbsVectorSearchList").doesNotExist())
                .andExpect(jsonPath("$.pagination").doesNotExist())
                .andExpect(content().string(not(containsString("internal-host"))));
    }

    @Test
    void noHitsReturnsSuccessfulEmptyPages() throws Exception {
        when(client.search(any(SearchRequest.class), eq(BoardVO.class))).thenReturn(response(false, 0, List.of()));
        when(client.search(any(SearchRequest.class), eq(BoardVectorVO.class))).thenReturn(response(false, 0, List.of()));

        mockMvc.perform(post("/ext/ops/textSearchResult").param("searchWrd", "test").param("searchCnd", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bbsTextSearchList").isArray())
                .andExpect(jsonPath("$.bbsTextSearchList").isEmpty())
                .andExpect(jsonPath("$.pagination").isString());
        mockMvc.perform(post("/ext/ops/vectorSearchResult").param("searchWrd", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bbsVectorSearchList").isArray())
                .andExpect(jsonPath("$.bbsVectorSearchList").isEmpty())
                .andExpect(jsonPath("$.pagination").isString());
    }

    private static <T> SearchResponse<T> response(boolean timedOut, int failed, List<Hit<T>> hits) {
        return new SearchResponse.Builder<T>().took(1).timedOut(timedOut)
                .shards(s -> s.total(2).successful(2 - failed).failed(failed))
                .hits(h -> h.hits(hits).total(t -> t.value(hits.size()).relation(TotalHitsRelation.Eq)))
                .build();
    }

    @Test
    void unrelatedArgumentErrorRemainsBadRequest() throws Exception {
        when(client.search(any(SearchRequest.class), eq(BoardVO.class)))
                .thenThrow(new IllegalArgumentException("invalid query"));

        mockMvc.perform(post("/ext/ops/textSearchResult").param("searchWrd", "test"))
                .andExpect(status().isBadRequest());
    }

}
