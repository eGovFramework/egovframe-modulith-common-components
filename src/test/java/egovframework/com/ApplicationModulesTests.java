package egovframework.com;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Spring Modulith 모듈 경계 검증. 모듈 간 순환 참조, 캡슐화 위반(비-API 패키지에 대한 외부
 * 모듈의 접근)을 정적으로 검출한다. 실패하면 어떤 클래스가 어떤 모듈 경계를 어겼는지 메시지에
 * 그대로 나온다.
 */
class ApplicationModulesTests {

    ApplicationModules modules = ApplicationModules.of(EgovModulithApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    @Test
    void printsModuleStructure() {
        System.out.println(modules);
    }

    /**
     * target/spring-modulith-docs/ 에 모듈 다이어그램(PlantUML)과 모듈별 캔버스(AsciiDoc)를 생성.
     * docs/modulith/ 로 복사해두는 건 별도 스크립트(scripts/generate-modulith-docs.sh)가 담당.
     */
    @Test
    void writesDocumentationSnippets() {
        new Documenter(modules).writeDocumentation();
    }

}
