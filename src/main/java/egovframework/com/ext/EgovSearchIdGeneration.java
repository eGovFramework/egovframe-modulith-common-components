package egovframework.com.ext;

import org.egovframe.rte.fdl.idgnr.impl.EgovTableIdGnrServiceImpl;
import org.egovframe.rte.fdl.idgnr.impl.strategy.EgovIdGnrStrategyImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 검색 모듈 ID 생성 (검색엔진 연계 동기화 로그)
 */
@Configuration
public class EgovSearchIdGeneration {

    @Bean(name = "bbsSyncLogStrategy")
    public EgovIdGnrStrategyImpl bbsSyncLogStrategy() {
        EgovIdGnrStrategyImpl egovIdGnrStrategyImpl = new EgovIdGnrStrategyImpl();
        egovIdGnrStrategyImpl.setPrefix("SYNC_");
        egovIdGnrStrategyImpl.setCipers(15);
        egovIdGnrStrategyImpl.setFillChar('0');
        return egovIdGnrStrategyImpl;
    }

    @Bean(name = "egovBbsSyncLogIdGnrService", destroyMethod = "destroy")
    public EgovTableIdGnrServiceImpl egovBbsSyncLogIdGnrService(@Qualifier("idGenerationDataSource") DataSource dataSource) {
        EgovTableIdGnrServiceImpl egovTableIdGnrServiceImpl = new EgovTableIdGnrServiceImpl();
        egovTableIdGnrServiceImpl.setDataSource(dataSource);
        egovTableIdGnrServiceImpl.setStrategy(bbsSyncLogStrategy());
        egovTableIdGnrServiceImpl.setBlockSize(10);
        egovTableIdGnrServiceImpl.setTable("COMTECOPSEQ");
        egovTableIdGnrServiceImpl.setTableName("SYNC_ID");
        return egovTableIdGnrServiceImpl;
    }

}
