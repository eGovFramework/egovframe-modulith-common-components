package egovframework.com.uat.uia.api;

/**
 * 로그인 접속 IP 제한 확인. 로그인정책(COMTNLOGINPOLICY)을 소유한 모듈이 구현한다.
 */
public interface LoginIpPolicy {

    /**
     * 사용자의 로그인정책이 제한 사용(LMTT_AT=Y)이고 접속 IP 가 정책에 등록된 IP 가 아니면 true (로그인 차단 대상).
     */
    boolean isRestricted(String userId, String remoteAddr);

}
