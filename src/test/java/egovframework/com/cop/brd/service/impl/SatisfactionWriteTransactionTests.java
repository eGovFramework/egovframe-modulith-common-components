package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.brd.entity.Stsfdg;
import egovframework.com.cop.brd.repository.EgovStsfdgRepository;
import egovframework.com.cop.brd.service.EgovStsfdgService;
import egovframework.com.cop.brd.service.StsfdgVO;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class SatisfactionWriteTransactionTests {

    @Autowired
    EgovStsfdgService service;

    @Autowired
    EgovStsfdgRepository repository;

    @Test
    void insertPersistsSatisfactionRating() throws FdlException {
        StsfdgVO vo = new StsfdgVO();
        vo.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        vo.setNttId(91842L);
        vo.setStsfdg(5);
        vo.setStsfdgCn("만족");

        int result = service.insertStsfdg(vo, Map.of("uniqId", "TEST1", "userName", "테스트1"));

        assertThat(result).isZero();
        assertThat(vo.getStsfdgNo()).isNotBlank();
        Stsfdg saved = repository.findById(vo.getStsfdgNo()).orElseThrow();
        assertThat(saved.getBbsId()).isEqualTo("BBSMSTR_000000000001DEFAULTBBS");
        assertThat(saved.getStsfdg()).isEqualTo(5);
        assertThat(saved.getFrstRegisterId()).isEqualTo("TEST1");
    }

    @Test
    void deleteDeactivatesExistingRating() throws FdlException {
        StsfdgVO vo = new StsfdgVO();
        vo.setBbsId("BBSMSTR_000000000001DEFAULTBBS");
        vo.setNttId(91842L);
        vo.setStsfdg(5);
        service.insertStsfdg(vo, Map.of("uniqId", "TEST1", "userName", "테스트1"));

        int result = service.deleteStsfdg(vo.getStsfdgNo(), Map.of("uniqId", "TEST1"));

        assertThat(result).isEqualTo(1);
        Stsfdg deleted = repository.findById(vo.getStsfdgNo()).orElseThrow();
        assertThat(deleted.getUseAt()).isEqualTo("N");
        assertThat(deleted.getLastUpdusrId()).isEqualTo("TEST1");
    }
}
