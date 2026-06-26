# ArchUnit 연습 프로젝트 학습 가이드

Java 17 · Spring Boot 3.3.x · Gradle · `archunit-junit5` 기반 아키텍처 검증 연습 세트입니다.

`user` 도메인은 **모든 규칙을 준수하는 모범 사례**, `order` 도메인에는 **의도적으로 규칙을 위반한 코드 4종**이 들어 있습니다.

---

## 1. 패키지 구조

```
com.abcms.archunit
├── user                      # ✅ 규칙을 모두 지키는 정상 도메인 (참고용)
│   ├── controller/UserController.java      (@RestController → UserService 만 의존)
│   ├── service/UserService.java            (@Service → UserRepository 만 의존)
│   ├── repository/UserRepository.java      (@Repository)
│   └── model/User.java
└── order                     # 🚨 의도적 위반이 들어 있는 도메인
    ├── controller
    │   ├── OrderController.java            🚨 #1 Repository 직접 참조
    │   └── LegacyOrderController.java      🚨 #3 controller 인데 @Service
    ├── service
    │   ├── OrderService.java               (notification 을 참조 → #4 사이클의 한 축)
    │   └── OrderManager.java               🚨 #2 'Service' 접미사 아님
    ├── notification
    │   └── OrderNotificationService.java   🚨 #4 service 를 역참조 → 사이클 완성
    ├── repository/OrderRepository.java
    └── model/Order.java
```

테스트는 `src/test/java/com/abcms/archunit/architecture` 아래에 있습니다.

---

## 2. 실행 방법

```bash
./gradlew test          # 전체 실행 (아키텍처 위반 테스트 5건이 FAIL 하는 것이 정상)
./gradlew test --tests "com.abcms.archunit.architecture.*"   # 아키텍처 테스트만
```

리포트: `build/reports/tests/test/index.html`

**기대 결과: 9개 중 5개 FAIL** (의도된 결과)

| 테스트 | 결과 | 잡아낸 위반 |
|---|---|---|
| `MyArchunitExApplicationTests.contextLoads` | ✅ PASS | (스프링 컨텍스트 정상 기동) |
| Controller 는 Repository 를 직접 참조하면 안 된다 | ❌ FAIL | #1 |
| 계층형 아키텍처 의존 방향 | ❌ FAIL | #1 |
| service 패키지 클래스 이름은 'Service' 로 끝나야 한다 | ❌ FAIL | #2 |
| controller 패키지 클래스는 @RestController 여야 한다 | ❌ FAIL | #3 |
| order 하위 패키지 순환 참조 없어야 한다 | ❌ FAIL | #4 |
| controller 이름은 'Controller' 로 끝나야 한다 | ✅ PASS | (통과 규칙 예시) |
| service 는 @Service 여야 한다 | ✅ PASS | (통과 규칙 예시) |
| repository 는 @Repository 여야 한다 | ✅ PASS | (통과 규칙 예시) |

> 학습 목적상 위반을 일부러 남겨 둔 것이므로 `./gradlew build` 는 실패합니다.
> "테스트가 통과하는 상태"를 만들고 싶다면 아래 비포&애프터대로 리팩토링하세요.

---

## 3. 비포 & 애프터 (위반별 리팩토링 가이드)

### 🚨 위반 #1 — Controller 가 Repository 를 직접 참조 (레이어 의존)

ArchUnit 메시지:
```
Rule 'no classes that reside in a package '..controller..' should depend on
classes that reside in a package '..repository..'' was violated (3 times):
  OrderController.<init> has parameter of type OrderRepository
  OrderController.orderRepository has type OrderRepository
  OrderController.find(...) calls OrderRepository.findById(...)
```

**Before** — `order/controller/OrderController.java`
```java
public OrderController(OrderService orderService, OrderRepository orderRepository) {
    this.orderService = orderService;
    this.orderRepository = orderRepository;   // 🚨 Repository 직접 주입
}

@GetMapping("/{id}")
public Order find(@PathVariable Long id) {
    return orderRepository.findById(id)        // 🚨 Service 우회
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
}
```

**After** — Repository 의존을 제거하고 Service 에 위임
```java
public OrderController(OrderService orderService) {
    this.orderService = orderService;          // ✅ Service 에만 의존
}

@GetMapping("/{id}")
public Order find(@PathVariable Long id) {
    return orderService.findOrder(id);         // ✅ 조회도 Service 통해서
}
```
> `OrderService.findOrder(Long)` 는 이미 구현되어 있습니다. import 의 `OrderRepository` 도 삭제하세요.

---

### 🚨 위반 #2 — service 패키지인데 이름이 'Service' 로 안 끝남 (네이밍)

ArchUnit 메시지:
```
Rule 'classes that reside in a package '..service..' should have simple name
ending with 'Service'' was violated (1 times):
  Class OrderManager does not have simple name ending with 'Service'
```

**Before** — `order/service/OrderManager.java`
```java
@Service
public class OrderManager { ... }              // 🚨 'Service' 접미사 없음
```

**After** — 역할에 맞게 이름을 `...Service` 로 변경 (파일/클래스명 모두 변경)
```java
@Service
public class OrderReorderService { ... }       // ✅ Service 접미사
```
> 또는 재주문이 별도 계층 책임이 아니라면 `OrderService` 에 메서드로 흡수해도 됩니다.

---

### 🚨 위반 #3 — controller 패키지인데 @Service 사용 (애노테이션 오용)

ArchUnit 메시지:
```
Rule 'classes that reside in a package '..controller..' should be annotated
with @RestController' was violated (1 times):
  Class LegacyOrderController is not annotated with @RestController
```

**Before** — `order/controller/LegacyOrderController.java`
```java
import org.springframework.stereotype.Service;

@Service                                       // 🚨 표현 계층인데 @Service
public class LegacyOrderController {
    public String legacyEndpoint() { return "legacy-order"; }
}
```

**After (방법 A)** — 진짜 컨트롤러라면 올바른 스테레오타입으로 교체
```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                                // ✅ 표현 계층에 맞는 애노테이션
public class LegacyOrderController {
    @GetMapping("/legacy-order")
    public String legacyEndpoint() { return "legacy-order"; }
}
```
**After (방법 B)** — 사실 서비스 로직이었다면 클래스를 `..service..` 패키지로 이동하고 이름도 `...Service` 로 변경.

---

### 🚨 위반 #4 — 패키지 간 순환 참조 (Cycle)

ArchUnit 메시지:
```
Rule 'slices matching 'com.abcms.archunit.order.(*)..' should be free of cycles':
  Cycle detected: Slice notification -> Slice service -> Slice notification
```
`order.service` → `order.notification` (OrderService 가 알림 호출) 이고,
`order.notification` → `order.service` (OrderNotificationService 가 OrderService 를 역참조) 라서 사이클이 생깁니다.

**Before** — `order/notification/OrderNotificationService.java`
```java
import com.abcms.archunit.order.service.OrderService;   // 🚨 하위→상위 역참조

public void resendAfterCancel(OrderService orderService, Long orderId) {
    orderService.cancel(orderId);              // 🚨 service 를 다시 호출 → 사이클
}
```

**After** — 의존 방향을 한쪽으로 정리 (notification 은 service 를 몰라야 함)
```java
// OrderService(상위)가 흐름을 주도하고, notification(하위)은 알림만 담당한다.
public void resendAfterCancel(Long orderId) {  // ✅ OrderService 참조 제거
    System.out.println("[알림] 주문 취소 후 재처리. orderId=" + orderId);
}
```
그리고 취소→재알림 흐름은 상위인 `OrderService` 에서 조립합니다.
```java
// OrderService 안에서
public void cancel(Long id) {
    // ... 취소 처리 ...
    notificationService.resendAfterCancel(id); // ✅ 단방향: service → notification
}
```
> 핵심 원칙: **의존은 항상 한 방향으로만.** 하위 모듈이 상위 모듈을 알아야 한다면
> 보통 인터페이스(콜백/이벤트)로 의존을 역전(DIP)시킵니다.

---

## 4. 사용한 ArchUnit API 요약

| 목적 | API |
|---|---|
| 클래스 임포트(테스트 제외) | `new ClassFileImporter().withImportOption(DO_NOT_INCLUDE_TESTS).importPackages(...)` |
| 금지 규칙 | `noClasses().that()...should().dependOnClassesThat()...` |
| 계층 규칙 | `layeredArchitecture().layer(...).whereLayer(...).mayOnlyBeAccessedByLayers(...)` |
| 네이밍 | `classes().that()...should().haveSimpleNameEndingWith("Service")` |
| 애노테이션 | `classes().that()...should().beAnnotatedWith(RestController.class)` |
| 순환 참조 | `slices().matching("...(*)..").should().beFreeOfCycles()` |
| 이유 명시 | `.because("...")` — 실패 메시지에 함께 출력됨 |

> 참고: `archunit-junit5` 의 `@AnalyzeClasses` + `@ArchTest` (static `ArchRule` 필드) 스타일도
> 가능합니다. 본 프로젝트는 메서드별 `@DisplayName` 과 주석을 명확히 달기 위해
> 일반 JUnit5 `@Test` + `rule.check(classes)` 스타일을 사용했습니다.
