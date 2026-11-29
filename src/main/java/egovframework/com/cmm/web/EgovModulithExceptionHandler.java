package egovframework.com.cmm.web;

import egovframework.com.cmm.security.ownership.OwnershipAuthorizationManager.OwnershipDecision;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.ModelAndView;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 필수 파라미터 누락 등 잘못된 요청 값으로 발생하는 예외를 500 대신 400 으로 응답한다.
 * (예: bbsId 누락 시 QueryDSL eq(null), Spring Data findById(null))
 * 소유권 확인(@OwnerCheck)에서 거부된 요청은 403 으로 응답한다.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class EgovModulithExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler({IllegalArgumentException.class, InvalidDataAccessApiUsageException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(Exception e, HttpServletRequest request) {
        log.warn("Bad request {} : {}", request.getRequestURI(), e.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        body.put("message", "요청 값이 올바르지 않습니다.");
        body.put("path", request.getRequestURI());
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 서비스 계층의 인증·권한 확인(assertAuthenticated, assertOwner)에서 발생한 예외를 500 대신 401/403 으로 응답한다.
     * 그 외 IllegalStateException 은 그대로 전파한다.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleDenied(IllegalStateException e, HttpServletRequest request) {
        String message = e.getMessage();
        HttpStatus status;
        if ("인증 정보가 없습니다.".equals(message)) {
            status = HttpStatus.UNAUTHORIZED;
        } else if (message != null && message.contains("권한")) {
            status = HttpStatus.FORBIDDEN;
        } else {
            throw e;
        }
        log.warn("Denied {} : {}", request.getRequestURI(), message);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "forbidden");
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    /**
     * 등록자가 아니거나 수정·삭제할 수 없는 상태인 리소스의 수정 화면·수정·삭제 요청. 화면 요청은 권한 없음 화면, API 요청은 안내메시지(JSON)로 응답한다.
     * 소유권 확인이 아닌 메서드 인가 거부는 Spring Security 처리로 넘긴다.
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Object handleOwnershipDenied(AuthorizationDeniedException e, HttpServletRequest request, HandlerMethod handlerMethod) {
        if (!(e.getAuthorizationResult() instanceof OwnershipDecision decision)) {
            throw e;
        }
        log.warn("Ownership denied {}", request.getRequestURI());

        if (String.class.equals(handlerMethod.getMethod().getReturnType())) {
            return new ModelAndView("forward:/uat/uia/accessDenied");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "forbidden");
        body.put("message", messageSource.getMessage(decision.getMessageCode(), null, LocaleContextHolder.getLocale()));
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

}
