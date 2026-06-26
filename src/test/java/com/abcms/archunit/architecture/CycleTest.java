package com.abcms.archunit.architecture;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// 패키지 간 순환 참조 검증 (위반 #4: order.service ↔ order.notification).
@DisplayName("순환 참조 방지 규칙")
class CycleTest extends ArchitectureBase {

    @Test
    @DisplayName("order 하위 패키지들 사이에는 순환 참조가 없어야 한다")
    void orderSubPackagesShouldBeFreeOfCycles() {
        ArchRule rule = slices()
                .matching("com.abcms.archunit.order.(*)..")
                .should().beFreeOfCycles();

        rule.check(PRODUCTION_CLASSES);
    }
}
