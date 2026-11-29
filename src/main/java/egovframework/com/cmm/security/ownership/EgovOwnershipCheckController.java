package egovframework.com.cmm.security.ownership;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 수정·삭제 버튼 클릭 시 화면에서 등록자 여부와 수정·삭제 가능 상태를 확인하는 API.
 * 각 모듈 경로 하위(예: /cop/bls/ownershipCheck, /uss/olp/qmc/ownershipCheck)로 제공하여 모듈의 URL 권한을 그대로 적용받는다.
 */
@RestController
@RequiredArgsConstructor
public class EgovOwnershipCheckController {

    private final OwnershipVerifier ownershipVerifier;
    private final MessageSource messageSource;

    @PostMapping({"/{module}/{component}/ownershipCheck", "/{module}/{group}/{component}/ownershipCheck"})
    public ResponseEntity<?> ownershipCheck(@RequestBody Map<String, Object> body) {
        Object resource = body.get("resource");
        if (!(resource instanceof String name) || !ownershipVerifier.supports(name)) {
            throw new IllegalArgumentException("Unknown ownership resource: " + resource);
        }
        Optional<String> deniedMessageCode = ownershipVerifier.findDeniedMessageCode(name, body,
                SecurityContextHolder.getContext().getAuthentication());

        Map<String, Object> response = new HashMap<>();
        response.put("owner", deniedMessageCode.isEmpty());
        deniedMessageCode.ifPresent(code ->
                response.put("message", messageSource.getMessage(code, null, LocaleContextHolder.getLocale())));
        return ResponseEntity.ok(response);
    }

}
