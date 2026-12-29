package egovframework.com;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"egov.page.unit=2", "egov.page.size=5"})
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class ListPaginationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void insertMatchingRows() {
        for (int i = 1; i <= 3; i++) {
            String name = "page-row-" + i;
            jdbcTemplate.update("INSERT INTO COMTCCMMNCLCODE (CL_CODE, CL_CODE_NM, USE_AT) VALUES (?, ?, 'Y')",
                    "PG" + i, name);
            jdbcTemplate.update("INSERT INTO COMTCCMMNCODE (CODE_ID, CODE_ID_NM, CL_CODE, USE_AT) VALUES (?, ?, ?, 'Y')",
                    "PAGE0" + i, name, "PG" + i);
            jdbcTemplate.update("INSERT INTO COMTCCMMNDETAILCODE (CODE_ID, CODE, CODE_NM, USE_AT) VALUES (?, 'A', ?, 'Y')",
                    "PAGE0" + i, name);
            jdbcTemplate.update("""
                    INSERT INTO COMTNQESTNRINFO (QUSTNR_TMPLAT_ID, QESTNR_ID, QUSTNR_SJ, QUSTNR_TRGET, FRST_REGISTER_ID)
                    VALUES ('QTMPLA_0000000000001', ?, ?, '5', 'USRCNFRM_99999999999')
                    """, "QMANAGE_00000000001" + i, name);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "/sym/ccm/cca, cmmnCodeList, 2, codeIdNm, 1, 3",
            "/sym/ccm/ccc, cmmnClCodeList, 2, clCodeNm, 1, 3",
            "/sym/ccm/cde, cmmnDetailCodeList, 3, codeNm, 1, 3",
            "/uss/olp/qri, qustnrRspnsResultList, 1, qustnrSj, 3, 1"
    })
    void listUsesConfiguredRowCountAcrossPages(String path, String list, String condition, String field,
                                                int first, int last) throws Exception {
        String names = "$." + list + "[*]." + field;
        mockMvc.perform(post(path + "/" + list).param("searchCondition", condition)
                        .param("searchKeyword", "page-row-").param("pageIndex", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paginationInfo.totalPageCount").value(2))
                .andExpect(jsonPath(names, contains("page-row-" + first, "page-row-2")));

        mockMvc.perform(post(path + "/" + list).param("searchCondition", condition)
                        .param("searchKeyword", "page-row-").param("pageIndex", "2").param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paginationInfo.pageSize").value(5))
                .andExpect(jsonPath("$.paginationInfo.firstRecordIndex").value(2))
                .andExpect(jsonPath(names, contains("page-row-" + last)));
    }
}
