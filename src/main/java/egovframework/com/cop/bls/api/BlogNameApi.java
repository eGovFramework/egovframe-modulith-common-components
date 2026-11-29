package egovframework.com.cop.bls.api;

import java.util.Optional;

/**
 * 블로그 이름 조회 API. 상세 화면에 표시하는 주소(GET)로 바로 들어올 때 목록 화면에 필요한 이름을 조회한다.
 */
public interface BlogNameApi {

    /**
     * @return 사용 중(USE_AT = 'Y')인 블로그의 이름, 없으면 빈 값
     */
    Optional<String> findNameInUse(String blogId);

}
