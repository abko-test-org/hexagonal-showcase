## Spring Boot로 구현하는 헥사고날 아키텍처 Showcase 프로젝트 설계서

### 1. 프로젝트 개요

- **프로젝트명**: Hexagonal Order Service
- **목표**: 헥사고날 아키텍처(Hexagonal Architecture, Ports and Adapters)의 핵심 개념을 명확하게 보여주는 간단한 주문 관리 시스템을 Spring Boot로 구현한다.
- **주요 기능**:
    1.  주문 생성 (Create Order)
    2.  주문 조회 (Get Order)
- **핵심 showcase 포인트**:
    - **내부(Inside)와 외부(Outside)의 완벽한 분리**: 애플리케이션의 핵심 비즈니스 로직(내부)이 외부 기술(DB, Web 등)에 전혀 의존하지 않도록 설계한다.
    - **포트(Port)와 어댑터(Adapter)의 명확한 역할**: 인터페이스(Port)를 통해 내부와 외부가 소통하고, 구현체(Adapter)를 쉽게 교체할 수 있는 구조를 보여준다.
    - **의존성 규칙**: 모든 의존성은 외부에서 내부로만 향한다.

---

### 2. 헥사고날 아키텍처 핵심 개념 시각화

이 프로젝트는 아래 다이어그램 구조를 코드로 그대로 구현하는 것을 목표로 합니다.

```
+-----------------------------------------------------------------+
|   외부 영역 (Outside) - 어댑터 (Adapters)                        |
|                                                                 |
| +---------------------+      +--------------------------------+ |
| |   Driving Adapter   |      |        Driven Adapter          | |
| | (e.g., WebController)|      | (e.g., DB Repository, Message) | |
| +---------------------+      +--------------------------------+ |
|          | ▲                            |   ▲                    |
|          |                              |   |                    |
|          | Implements                   |   | Implements         |
|          ▼                              |   ▼                    |
+-----------------------------------------------------------------+
           |                              |
      (호출) |                              | (호출)
           ▼                              ▼
+-----------------------------------------------------------------+
|   내부 영역 (Inside) - 애플리케이션 코어 (Application Core)        |
|                                                                 |
| +---------------------+      +--------------------------------+ |
| |    Inbound Port     | ---> |         Domain Model &         | |
| | (e.g., UseCase I/F) |      |          Business Logic        | |
| +---------------------+      +--------------------------------+ |
|                                       |                         |
|                                       | Uses                    |
|                                       ▼                         |
|                              +--------------------------------+ |
|                              |          Outbound Port         | |
|                              |   (e.g., Repository I/F)       | |
|                              +--------------------------------+ |
+-----------------------------------------------------------------+
```

- **Application Core (내부)**: 순수한 비즈니스 로직의 집합. 외부 세계에 대한 지식이 전혀 없다.
- **Ports (경계)**: 내부와 외부를 연결하는 인터페이스.
    - **Inbound Port**: 외부의 요청을 내부로 전달하는 창구. (e.g., `CreateOrderUseCase`)
    - **Outbound Port**: 내부가 외부의 기능(DB 저장, 메시지 발행 등)을 요청하는 창구. (e.g., `OrderRepositoryPort`)
- **Adapters (외부)**: 외부 기술을 구현한 부분. Port 인터페이스를 구현하거나 사용한다.
    - **Driving Adapter**: 애플리케이션을 *호출하는* 주체. (e.g., `OrderWebController`)
    - **Driven Adapter**: 애플리케이션에 의해 *호출되는* 주체. (e.g., `OrderPersistenceAdapter`)

---

### 3. 프로젝트 구조 (패키지 설계)

패키지 구조만으로 아키텍처가 드러나도록 설계합니다.

```
├── HexagonalOrderApplication.java
│
├── application                     //  <-- 내부 영역 (Application Core)
│   ├── domain                      // 순수 도메인 모델 (POJO)
│   │   └── Order.java
│   │
│   ├── port                        // 포트 인터페이스
│   │   ├── in                      // Inbound Ports
│   │   │   └── CreateOrderUseCase.java
│   │   │   └── GetOrderQuery.java
│   │   └── out                     // Outbound Ports
│   │       └── SaveOrderPort.java
│   │       └── LoadOrderPort.java
│   │
│   └── service                     // Inbound Port의 구현체 (비즈니스 로직)
│       └── OrderService.java
│
├── adapter                         // <-- 외부 영역 (Adapters)
│   ├── in                          // Driving Adapters
│   │   └── web                     // Web Adapter
│   │       ├── OrderController.java
│   │       └── dto
│   │           ├── CreateOrderRequest.java
│   │           └── OrderResponse.java
│   │
│   └── out                         // Driven Adapters
│       └── persistence             // Persistence Adapter (DB)
│           ├── OrderPersistenceAdapter.java
│           ├── entity
│           │   └── OrderJpaEntity.java
│           ├── repository
│           │   └── OrderJpaRepository.java
│           └── mapper
│               └── OrderMapper.java
│
└── configuration                   // 스프링 설정 (Bean Wiring)
    └── BeanConfiguration.java
```

- **`application` 패키지**: 외부 프레임워크(`spring-web`, `spring-data-jpa` 등)에 대한 의존성이 **전혀 없어야 합니다.** 오직 순수 Java 코드와 도메인 로직만 존재합니다.
- **`adapter` 패키지**: 외부 기술을 다루는 모든 코드가 위치합니다. 이 패키지의 클래스들은 `application` 패키지의 `port` 인터페이스에 의존합니다.
- **`configuration` 패키지**: `application`과 `adapter`의 구현체를 연결(Wiring)해주는 역할을 합니다.

---

### 4. 주요 컴포넌트 설계

#### 4.1. Application Core (내부 영역)

##### 1) Domain Model (`application/domain/Order.java`)
- 순수한 비즈니스 데이터와 상태를 가진 POJO.
- 어떤 프레임워크 어노테이션(`@Entity`, `@Id` 등)도 사용하지 않는다.

```java
// application/domain/Order.java
public class Order {
    private Long id;
    private String product;
    private int quantity;
    // ... 생성자, Getter, 비즈니스 메소드
}
```

##### 2) Ports (`application/port`)
- **Inbound Port**: 유스케이스를 정의하는 인터페이스.

```java
// application/port/in/CreateOrderUseCase.java
public interface CreateOrderUseCase {
    Order createOrder(String product, int quantity);
}

// application/port/in/GetOrderQuery.java
public interface GetOrderQuery {
    Optional<Order> getOrder(Long id);
}
```
- **Outbound Port**: 내부 로직이 외부 시스템(DB 등)에 요청할 기능을 정의하는 인터페이스.

```java
// application/port/out/SaveOrderPort.java
public interface SaveOrderPort {
    Order save(Order order);
}

// application/port/out/LoadOrderPort.java
public interface LoadOrderPort {
    Optional<Order> findById(Long id);
}
```

##### 3) Service (Use Case 구현체)
- Inbound Port를 구현하고, 비즈니스 로직을 수행하며, 필요시 Outbound Port를 호출한다.
- **핵심**: `OrderService`는 `SaveOrderPort`와 `LoadOrderPort`가 인터페이스라는 것만 알 뿐, 그것이 JPA로 구현되었는지, MyBatis로 구현되었는지 전혀 알지 못한다.

```java
// application/service/OrderService.java
@Service // @Service는 편의를 위한 것이며, 본질적으로는 POJO여야 함
@RequiredArgsConstructor
public class OrderService implements CreateOrderUseCase, GetOrderQuery {

    private final SaveOrderPort saveOrderPort;
    private final LoadOrderPort loadOrderPort;

    @Override
    public Order createOrder(String product, int quantity) {
        // 비즈니스 로직 (e.g., 재고 확인, 가격 계산 등)
        Order newOrder = new Order(null, product, quantity);
        return saveOrderPort.save(newOrder);
    }

    @Override
    public Optional<Order> getOrder(Long id) {
        return loadOrderPort.findById(id);
    }
}
```

#### 4.2. Adapters (외부 영역)

##### 1) Driving Adapter: Web Adapter (`adapter/in/web`)
- Spring Web MVC를 사용하여 HTTP 요청을 받아 Inbound Port를 호출한다.
- DTO(Data Transfer Object)를 사용하여 외부 요청/응답 형식을 내부 도메인 모델과 분리한다.

```java
// adapter/in/web/OrderController.java
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderQuery getOrderQuery;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.createOrder(request.getProduct(), request.getQuantity());
        return ResponseEntity.ok(OrderResponse.fromDomain(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return getOrderQuery.getOrder(id)
                .map(order -> ResponseEntity.ok(OrderResponse.fromDomain(order)))
                .orElse(ResponseEntity.notFound().build());
    }
}
```

##### 2) Driven Adapter: Persistence Adapter (`adapter/out/persistence`)
- Outbound Port를 구현하여 실제 데이터베이스 연동을 처리한다.
- JPA, Spring Data JPA 등 특정 기술을 사용한다.
- **핵심**: 도메인 모델(`Order`)과 영속성 모델(`OrderJpaEntity`)을 분리하고, 어댑터 내에서 매핑을 책임진다. 이는 DB 스키마 변경이 비즈니스 로직에 영향을 주지 않도록 막아주는 중요한 역할이다.

```java
// adapter/out/persistence/OrderPersistenceAdapter.java
@Repository // @Component 계열 어노테이션
@RequiredArgsConstructor
public class OrderPersistenceAdapter implements SaveOrderPort, LoadOrderPort {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderMapper orderMapper;

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = orderMapper.toEntity(order);
        OrderJpaEntity savedEntity = orderJpaRepository.save(entity);
        return orderMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderJpaRepository.findById(id)
                .map(orderMapper::toDomain);
    }
}

// adapter/out/persistence/entity/OrderJpaEntity.java
@Entity @Table(name = "orders")
public class OrderJpaEntity {
    @Id @GeneratedValue
    private Long id;
    private String product;
    // ...
}
```

---

### 5. 의존성 흐름 정리 (주문 생성 예시)

1.  **`OrderController` (Driving Adapter)** 가 HTTP POST 요청을 받는다.
2.  `Controller`는 요청 DTO를 파싱하여 `CreateOrderUseCase` (**Inbound Port**)를 호출한다.
3.  `OrderService` (**Service**)가 호출되어 비즈니스 로직을 수행하고, `Order` **도메인 객체**를 생성한다.
4.  `Service`는 생성된 `Order` 객체를 저장하기 위해 `SaveOrderPort` (**Outbound Port**)를 호출한다.
5.  `OrderPersistenceAdapter` (**Driven Adapter**)가 `SaveOrderPort`의 구현체로서 호출된다.
6.  `Adapter`는 `Order` 도메인 객체를 `OrderJpaEntity`로 변환(매핑)한다.
7.  `OrderJpaRepository`를 통해 `OrderJpaEntity`를 데이터베이스에 저장한다.
8.  결과가 역순으로 `Controller`까지 전달되어 HTTP 응답으로 변환된다.

이 흐름에서 **`application`** 패키지에 속한 그 어떤 클래스도 **`adapter`** 패키지나 `spring-web`, `spring-data-jpa`에 대해 알지 못하는 것을 확인할 수 있습니다.

---

### 6. 기대 효과

- **유연성 및 확장성**: Web UI를 gRPC나 CLI로 변경하고 싶다면, `adapter/in`에 새로운 어댑터만 추가하면 된다. 비즈니스 로직은 전혀 수정할 필요가 없다.
- **테스트 용이성**: `OrderService`는 실제 DB 없이 Mock `SaveOrderPort`를 주입하여 쉽게 단위 테스트를 할 수 있다. 비즈니스 로직 검증에만 집중할 수 있다.
- **유지보수성**: 비즈니스 로직과 기술 인프라 코드가 물리적으로 분리되어 있어 코드 이해가 쉽고, 특정 기술의 변경(e.g., JPA -> jOOQ)이 비즈니스 로직에 미치는 영향을 최소화할 수 있다.

이 설계서는 헥사고날 아키텍처의 핵심 사상을 실제 코드로 명확하게 보여주는 것을 목표로 하며, 이 구조를 따르면 자연스럽게 견고하고 유연한 애플리케이션을 만들 수 있습니다.