package egovframework.com.cmm.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * EgovModulithAsyncConfig(@EnableAsync)가 적용되면 @ApplicationModuleListener가 발행 스레드가 아닌
 * applicationTaskExecutor 스레드에서, 발행 트랜잭션 커밋 이후에 실행되는지 검증한다. DB 없이 동작하도록
 * 아무 일도 하지 않는 트랜잭션 매니저를 사용한다.
 */
@SpringJUnitConfig(EgovModulithAsyncConfigTests.TestConfig.class)
@TestPropertySource(properties = "spring.task.execution.thread-name-prefix=modulith-event-")
class EgovModulithAsyncConfigTests {

    @Autowired
    ApplicationEventPublisher publisher;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    RecordingListener listener;

    @Test
    void moduleListenerRunsAsynchronouslyAfterCommit() throws Exception {
        String publisherThread = Thread.currentThread().getName();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> publisher.publishEvent(new SampleEvent()));

        String listenerThread = listener.thread().get(5, TimeUnit.SECONDS);
        assertThat(listenerThread).isNotEqualTo(publisherThread).startsWith("modulith-event-");
    }

    record SampleEvent() {
    }

    static class RecordingListener {
        private final CompletableFuture<String> thread = new CompletableFuture<>();

        // @Async/@Transactional 프록시를 거치므로 필드가 아닌 메서드로 접근해야 한다.
        CompletableFuture<String> thread() {
            return thread;
        }

        @ApplicationModuleListener
        void on(SampleEvent event) {
            thread.complete(Thread.currentThread().getName());
        }
    }

    // @TestConfiguration: @SpringBootTest 컴포넌트 스캔에서 제외해 실제 JPA 트랜잭션 매니저를 덮어쓰지 않게 한다.
    @TestConfiguration
    @EnableTransactionManagement
    @Import(EgovModulithAsyncConfig.class)
    @ImportAutoConfiguration(TaskExecutionAutoConfiguration.class)
    static class TestConfig {

        @Bean
        RecordingListener recordingListener() {
            return new RecordingListener();
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            return new AbstractPlatformTransactionManager() {
                @Override
                protected Object doGetTransaction() {
                    return new Object();
                }

                @Override
                protected void doBegin(Object transaction, TransactionDefinition definition) {
                }

                @Override
                protected void doCommit(DefaultTransactionStatus status) {
                }

                @Override
                protected void doRollback(DefaultTransactionStatus status) {
                }
            };
        }
    }

}
