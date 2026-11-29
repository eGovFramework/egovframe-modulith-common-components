package egovframework.com.cop.cmy.api;

import java.util.Optional;

/**
 * 커뮤니티 이름 조회 API. 상세 화면에 표시하는 주소(GET)로 바로 들어올 때 목록 화면에 필요한 이름을 조회한다.
 */
public interface CommunityNameApi {

    /**
     * @return 사용 중(USE_AT = 'Y')인 커뮤니티의 이름, 없으면 빈 값
     */
    Optional<String> findNameInUse(String cmmntyId);

}
