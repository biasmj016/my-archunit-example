package com.abcms.archunit.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("레이어 의존성 규칙")
class LayerDependencyTest extends ArchitectureBase {

    @Test
    @DisplayName("Controller 는 Repository 를 직접 참조해서는 안 된다 (반드시 Service 를 거쳐야 함)")
    void controllerShouldNotDependOnRepository() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .because("Controller 는 데이터 접근을 Service 에 위임해야 하며 Repository 에 직접 의존하면 안 됩니다.");

        rule.check(PRODUCTION_CLASSES);
    }

    @Test
    @DisplayName("계층형 아키텍처 의존 방향(Controller → Service → Repository)을 지켜야 한다")
    void layeredArchitectureShouldBeRespected() {
        ArchRule rule = layeredArchitecture().consideringAllDependencies()
                .layer("Controller").definedBy("..controller..")
                // 알림(notification)도 비즈니스 계층으로 간주
                .layer("Service").definedBy("..service..", "..notification..")
                .layer("Repository").definedBy("..repository..")
                .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
                .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller")
                .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service");

        rule.check(PRODUCTION_CLASSES);
    }
}
