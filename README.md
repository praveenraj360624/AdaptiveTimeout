# Adaptive Timeout Spring Boot Starter

**Named Adaptive Timeout Orchestration**: dynamically enforce total API time budgets with predictive abort.

## Features
- Annotate endpoints with `@AdaptiveTimeout(qualifier="...")`
- Central YAML configuration defines global budget per API and downstream services
- Predictive abort if remaining time insufficient
- Supports **Mono** and **CompletableFuture**
- Returns custom exception `ServerTookLongToProcessException`
- Fully AOP-based; minimal wiring required

## Installation

Include as dependency:

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>adaptive-timeout-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Usage

```java
@AdaptiveTimeout(qualifier = "userOnboarding")
public Mono<Map<String, Object>> onboardUser() {
    return Mono.zip(
        userClient.getUserDetails(),
        orderClient.getOrders(),
        inventoryClient.getInventory()
    ).map(tuple -> Map.of(
        "user", tuple.getT1(),
        "orders", tuple.getT2(),
        "inventory", tuple.getT3()
    ));
}
```

Exception handling:

```java
@ExceptionHandler(ServerTookLongToProcessException.class)
public ResponseEntity<Map<String,String>> handleTimeout(ServerTookLongToProcessException ex) {
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                         .body(Map.of("message", ex.getMessage()));
}
```