package egovframework.com.cmm.config;

import jakarta.validation.Validator;
import org.egovframe.rte.fdl.cmmn.trace.LeaveaTrace;
import org.egovframe.rte.fdl.cmmn.trace.handler.DefaultTraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.handler.TraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.manager.DefaultTraceHandleManager;
import org.egovframe.rte.fdl.cmmn.trace.manager.TraceHandlerService;
import org.egovframe.rte.ptl.reactive.validation.EgovValidation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

/**
 * 공통 빈 설정 (메시지, 로케일, 검증, Trace)
 */
@Configuration
public class EgovModulithCommon {

    @Bean
    public ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(
                "classpath:/messages/egovframework/com/message-common",
                "classpath:/messages/egovframework/com/cmm/message",
                "classpath:/messages/egovframework/com/uat/uia/message",
                "classpath:/messages/egovframework/com/uat/uap/message",
                "classpath:/messages/egovframework/com/sec/gmt/message",
                "classpath:/messages/egovframework/com/sec/ram/message",
                "classpath:/messages/egovframework/com/sec/rgm/message",
                "classpath:/messages/egovframework/com/sec/rmt/message",
                "classpath:/messages/egovframework/com/sym/ccm/cca/message",
                "classpath:/messages/egovframework/com/sym/ccm/ccc/message",
                "classpath:/messages/egovframework/com/sym/ccm/cde/message",
                "classpath:/messages/egovframework/com/cop/bbs/message",
                "classpath:/messages/egovframework/com/cop/bls/message",
                "classpath:/messages/egovframework/com/cop/brd/message",
                "classpath:/messages/egovframework/com/cop/cmy/message",
                "classpath:/messages/egovframework/com/ext/ops/message",
                "classpath:/messages/egovframework/com/uss/olp/qim/message",
                "classpath:/messages/egovframework/com/uss/olp/qmc/message",
                "classpath:/messages/egovframework/com/uss/olp/qqm/message",
                "classpath:/messages/egovframework/com/uss/olp/qri/message",
                "classpath:/messages/egovframework/com/uss/olp/qrm/message",
                "classpath:/messages/egovframework/com/uss/olp/qtm/message",
                "classpath:/org/egovframe/rte/fdl/idgnr/messages/idgnr",
                "classpath:/org/egovframe/rte/fdl/property/messages/properties"
        );
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(60);
        return messageSource;
    }

    @Bean
    public MessageSourceAccessor messageSourceAccessor() {
        return new MessageSourceAccessor(messageSource());
    }

    @Bean
    public SessionLocaleResolver localeResolver() {
        return new SessionLocaleResolver();
    }

    @Bean
    public EgovValidation egovValidation(Validator validator) {
        return new EgovValidation(validator);
    }

    @Bean
    public DefaultTraceHandleManager traceHandlerService() {
        DefaultTraceHandleManager defaultTraceHandleManager = new DefaultTraceHandleManager();
        defaultTraceHandleManager.setReqExpMatcher(antPathMatcher());
        defaultTraceHandleManager.setPatterns(new String[]{"*"});
        defaultTraceHandleManager.setHandlers(new TraceHandler[]{defaultTraceHandler()});
        return defaultTraceHandleManager;
    }

    @Bean
    public LeaveaTrace leaveaTrace() {
        LeaveaTrace leaveaTrace = new LeaveaTrace();
        leaveaTrace.setTraceHandlerServices(new TraceHandlerService[]{traceHandlerService()});
        return leaveaTrace;
    }

    @Bean
    public AntPathMatcher antPathMatcher() {
        return new AntPathMatcher();
    }

    @Bean
    public DefaultTraceHandler defaultTraceHandler() {
        return new DefaultTraceHandler();
    }

}
