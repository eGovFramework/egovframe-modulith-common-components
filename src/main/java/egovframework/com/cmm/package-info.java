/**
 * 공통 인프라 (config, security, filter, pagination). OPEN 모듈로 모든 모듈에서 참조 가능
 */
@org.springframework.modulith.ApplicationModule(
        id = "common",
        displayName = "Common Infrastructure",
        type = org.springframework.modulith.ApplicationModule.Type.OPEN
)
package egovframework.com.cmm;
