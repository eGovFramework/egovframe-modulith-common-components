package egovframework.com.ext;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.async.HttpAsyncClientBuilder;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManager;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import javax.net.ssl.SSLContext;
import java.io.File;

/**
 * OpenSearch 클라이언트 설정
 */
@Configuration
@Slf4j
public class EgovSearchClient {

    @Value("${opensearch.protocol}")
    private String protocol;

    @Value("${opensearch.url}")
    private String url;

    @Value("${opensearch.port}")
    private int port;

    @Value("${opensearch.username}")
    private String username;

    @Value("${opensearch.password}")
    private String password;

    @Value("${opensearch.keystore.path:}")
    private String keystorePath;

    @Value("${opensearch.keystore.password:}")
    private String keystorePassword;

    @Bean
    @Lazy
    public OpenSearchClient openSearchClient() throws Exception {
        log.info("=== OpenSearch Client Bean 초기화 시작 ===");

        final HttpHost host = new HttpHost(protocol, url, port);
        log.info("HttpHost 생성 완료: {}://{}:{}", protocol, url, port);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        JacksonJsonpMapper jacksonJsonpMapper = new JacksonJsonpMapper(objectMapper);

        if ("http".equalsIgnoreCase(protocol)) {
            log.info("HTTP 프로토콜 사용 - 간단한 클라이언트 생성");
            final OpenSearchTransport transport = ApacheHttpClient5TransportBuilder
                    .builder(host)
                    .setHttpClientConfigCallback(HttpAsyncClientBuilder::disableContentCompression)
                    .setMapper(jacksonJsonpMapper)
                    .build();
            log.info("=== OpenSearch Client Bean 초기화 완료 (HTTP) ===");
            return new OpenSearchClient(transport);
        }

        // HTTPS: 인증 + TLS 검증
        log.info("HTTPS 프로토콜 사용 - SSL 및 인증 설정");

        final BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
                new AuthScope(host),
                new UsernamePasswordCredentials(username, password.toCharArray()));

        SSLContextBuilder sslContextBuilder = SSLContextBuilder.create();
        if (keystorePath != null && !keystorePath.isBlank()) {
            sslContextBuilder.loadTrustMaterial(
                    new File(keystorePath),
                    keystorePassword.toCharArray());
            log.info("SSLContext 생성 완료 (키스토어: {})", keystorePath);
        } else {
            log.info("SSLContext 생성 완료 (JVM 기본 TrustStore 사용)");
        }
        final SSLContext sslContext = sslContextBuilder.build();

        final ApacheHttpClient5TransportBuilder builder = ApacheHttpClient5TransportBuilder.builder(host);

        builder.setHttpClientConfigCallback(httpClientBuilder -> {
            final TlsStrategy tlsStrategy = ClientTlsStrategyBuilder.create()
                    .setSslContext(sslContext)
                    .build();

            final PoolingAsyncClientConnectionManager connectionManager = PoolingAsyncClientConnectionManagerBuilder
                    .create()
                    .setTlsStrategy(tlsStrategy)
                    .build();

            return httpClientBuilder
                    .disableContentCompression()
                    .setDefaultCredentialsProvider(credentialsProvider)
                    .setConnectionManager(connectionManager);
        });

        final OpenSearchTransport transport = builder.setMapper(jacksonJsonpMapper).build();
        log.info("=== OpenSearch Client Bean 초기화 완료 (HTTPS with TLS verification) ===");

        return new OpenSearchClient(transport);
    }
}
