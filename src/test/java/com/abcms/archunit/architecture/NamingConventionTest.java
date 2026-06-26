package com.abcms.archunit.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("네이밍 컨벤션 규칙")
class NamingConventionTest extends ArchitectureBase {

    @Test
    @DisplayName("service 패키지의 클래스 이름은 'Service' 로 끝나야 한다")
    void serviceClassesShouldHaveServiceSuffix() {
        ArchRule rule = classes()
                .that().resideInAPackage("..service..")
                .should().haveSimpleNameEndingWith("Service")
                .because("service 패키지의 클래스는 이름만으로 역할이 드러나도록 'Service' 접미사를 사용해야 합니다.");

        rule.check(PRODUCTION_CLASSES);
    }

    @Test
    @DisplayName("controller 패키지의 클래스 이름은 'Controller' 로 끝나야 한다")
    void controllerClassesShouldHaveControllerSuffix() {
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .should().haveSimpleNameEndingWith("Controller");

        rule.check(PRODUCTION_CLASSES);
    }
}
