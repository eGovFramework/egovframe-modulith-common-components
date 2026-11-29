package egovframework.com.cmm.config;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

/**
 * 애플리케이션 DataSource.
 * datasource.url(DB_URL) 미지정 시 내장 HSQLDB 를 사용하며, DATABASE/hsql 의 DDL·DML 스크립트(classpath:/db/hsql 로 패키징)를 기동 시 실행한다.
 * datasource.url 지정 시 해당 DB 에 HikariCP 로 연결한다. 스키마·데이터는 DATABASE/{db} 스크립트로 미리 적재해야 한다.
 * 보안 설정(egovframe-boot-starter-security)도 "dataSource" 빈을 사용한다.
 * 보안 스타터의 securityDataSourceFactoryBean 도 DataSource 타입이므로 @Primary 로 JPA 대상 지정.
 */
@Configuration
public class EgovModulithDataSource {

    @Value("${datasource.driver-class-name:}")
    private String driverClassName;
    @Value("${datasource.url:}")
    private String url;
    @Value("${datasource.username:}")
    private String username;
    @Value("${datasource.password:}")
    private String password;
    @Value("${datasource.hikari.maximum-pool-size:20}")
    private int maximumPoolSize;
    @Value("${datasource.hikari.connection-timeout:20000}")
    private long connectionTimeout;
    @Value("${datasource.hikari.idle-timeout:30000}")
    private long idleTimeout;
    @Value("${datasource.hikari.minimum-idle:5}")
    private int minimumIdle;
    @Value("${datasource.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Bean(name = "dataSource")
    @Primary
    public DataSource dataSource() {
        if (StringUtils.isBlank(url)) {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.HSQL)
                    .setName("com")
                    .setScriptEncoding("UTF-8")
                    .addScript("classpath:/db/hsql/com_DDL_hsql.sql")
                    .addScript("classpath:/db/hsql/com_DML_hsql.sql")
                    .build();
        }
        HikariDataSource dataSource = new HikariDataSource();
        if (StringUtils.isNotBlank(driverClassName)) {
            dataSource.setDriverClassName(driverClassName);
        }
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setMaximumPoolSize(maximumPoolSize);
        dataSource.setConnectionTimeout(connectionTimeout);
        dataSource.setIdleTimeout(idleTimeout);
        dataSource.setMinimumIdle(minimumIdle);
        dataSource.setMaxLifetime(maxLifetime);
        return dataSource;
    }

}
