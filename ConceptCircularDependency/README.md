# Circular dependencies in Spring

How can Spring create `A` if its constructor needs `B`, and create `B` if its constructor needs `A`? This module explores that question using two small examples: `A` and `B` in the `sample` package, and `OrderService` and `PaymentService` in the parent package. It is a Spring Framework console application built with Maven. Its `pom.xml` targets Java **25** and declares **`spring-context` 7.0.8**.

**Before you run it:** The checked-in `A.java` contains two active `public A()` constructors. Java rejects the duplicate signature before Spring starts. Several alternatives are preserved in comments. The notes below identify which lines are active and show how to try one example at a time.

[Source files](#source-files) · [How Spring starts](#how-spring-starts) · [Three different errors](#three-different-errors) · [Eager and lazy injection](#eager-and-lazy-injection) · [Practice walkthrough](#practice-walkthrough)

## Source files

| File | What to look for |
| --- | --- |
| [pom.xml](./pom.xml) | Sets Java source and target to `25` and includes the Spring Context library at compile scope. |
| [AppConfig.java](./src/main/java/org/jecrcuniversity/AppConfig.java) | `@Configuration` marks the configuration class. `@ComponentScan` searches `org.jecrcuniversity` and its subpackages. The class declares no `@Bean` methods. |
| [Main.java](./src/main/java/org/jecrcuniversity/Main.java) | The Java 25 entry point, `static void main()`, creates an `AnnotationConfigApplicationContext` and requests an `OrderService`. The call to `order.placeOrder()` is commented out. |
| [OrderService.java](./src/main/java/org/jecrcuniversity/OrderService.java) | `placeOrder()` prints `Order Placed` when called. The class’s `@Component`, its `PaymentService` field, the constructors accepting `PaymentService` and the call to `pay()` are commented out. |
| [PaymentService.java](./src/main/java/org/jecrcuniversity/PaymentService.java) | An active `@Component`. Spring must supply its `@Autowired OrderService orderService` field. `pay()` prints `Payment Done` when called. |
| [sample/A.java](./src/main/java/org/jecrcuniversity/sample/A.java) | `@Component` and `@Lazy(false)` are active. The first no-argument constructor creates `new B()`. The second prints `Eager A Created`. The constructors that accept a `B` are commented out. |
| [sample/B.java](./src/main/java/org/jecrcuniversity/sample/B.java) | `@Component` and `@Lazy(false)` are active. The class has both `B(A a)` and `B()`. The no-argument constructor prints `B created` and calls `new A()`. |

## How Spring starts

A **bean** is an object managed by Spring. **Dependency injection** means a class receives another object it needs through a constructor, field or method. In this module, `PaymentService` declares the required `OrderService` field and Spring is responsible for supplying it. This is an example of **inversion of control**.

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
OrderService order = context.getBean(OrderService.class);
```

1. **Create the context.** The first line starts the container using `AppConfig`. Component scanning finds `PaymentService`, `A` and `B` because their `@Component` annotations are active.
2. **Create and wire beans.** Spring normally creates singleton beans during context startup and resolves their required dependencies. This work happens inside the first line. It can fail before the variable `context` is assigned.
3. **Look up a bean.** If startup succeeds, `getBean(OrderService.class)` retrieves the managed `OrderService`. Retrieving an object does not call its business methods. `Order Placed` appears only when `placeOrder()` is called.

**Read the service dependency in the right direction.** The active `PaymentService` field requires `OrderService`. Component scanning has no active `@Component` on `OrderService`, and `AppConfig` does not register it another way. Once compilation is fixed, this is a missing dependency that can stop startup. The reverse service dependency appears only in commented examples.

## Three different errors

| What you see | When it happens | What it means in this module |
| --- | --- | --- |
| `constructor A() is already defined in class A` | Java compilation | Two constructors have the same name and parameter list. Different bodies do not make them overloads. Keep one no-argument constructor. |
| `StackOverflowError` | Java object construction | If you keep the `A()` that calls `new B()`, invoking that constructor enters `B()`, which calls `new A()` again. Each call starts another pair of objects. |
| `BeanCurrentlyInCreationException` | Spring resolves a constructor cycle | In the constructor-injection variation, `A(B b)` and `B(A a)` each require the other bean to be ready first. This exception may appear as a nested cause inside `UnsatisfiedDependencyException`. |

A missing `OrderService` produces a different diagnosis again. If Spring reports that it found **no qualifying bean** of that type, first check bean registration. Adding `@Lazy` cannot supply a missing bean.

### Why a constructor cycle has no starting point

The diagram shows the **constructor-injection variation**. Read each arrow as “needs this bean before its own constructor can finish.”

```mermaid
flowchart LR
    A["A(B b)"] -->|needs B| B["B(A a)"]
    B -->|needs A| A
```

`A` and `B` being annotated with `@Component` makes them candidates for Spring to manage. Calling `new B()` inside `A` still creates a separate Java object outside the container. Spring cannot resolve a chain of manual `new` calls on your behalf.

**Constructor selection matters in `B`.** Its two active constructors have different parameter lists, so both are legal Java. With neither constructor marked for injection and a no-argument constructor available, Spring uses `B()`. If `B(A a)` is the only constructor, Spring can use it for injection without `@Autowired`.

## Eager and lazy injection

| Where the annotation appears | What it changes |
| --- | --- |
| `@Lazy(false)` on `A` and `B` | Requests eager initialization, which is already the usual behaviour for singleton beans in this context. It does not resolve a constructor cycle. |
| `@Lazy` on a component class | Defers creation of that bean until it is needed. An eager bean that directly requires it can still trigger creation during startup. |
| `@Lazy` on the `B` parameter of `A(@Lazy B b)` | Spring injects a **proxy**, an object that can forward calls to the real `B`. The constructor can store that reference immediately. The proxy resolves its target when a method is called through it. |

```mermaid
sequenceDiagram
    participant S as Spring context
    participant A as A
    participant P as Proxy for B
    participant B as B
    S->>A: Construct A with a proxy for B
    S->>B: Construct B with the available A
    Note over A,B: After context startup
    A->>P: Call showB()
    P->>B: Resolve B and forward showB()
```

This is one possible creation order for the lazy-parameter variation. Because `B` is itself eager, Spring may already have created it by the time `showB()` runs. What is deferred is **A’s lookup of B through the proxy**. Calling `b.showB()` inside `A`’s constructor would request the target too early. The sample calls it after startup in the walkthrough below.

## Practice walkthrough

Use a local practice copy and JDK **25**. Each exercise builds on the previous one so you can change one dependency at a time.

### 1. Start with a one-way dependency

- In `A.java`, remove the first active `A()` constructor, the one that calls `new B()`. Keep the second one, which prints `Eager A Created`.
- In `B.java`, remove the active no-argument `B()` constructor and keep `B(A a)`. Spring can now create `A` first and pass it to `B`.
- In `OrderService.java`, enable the class-level `@Component`. This gives Spring a bean to inject into `PaymentService`. Leave the reverse `PaymentService` dependency in `OrderService` commented out.
- In `Main.java`, enable `order.placeOrder()` if you want to see the business method execute.

From the `ConceptCircularDependency` directory, run `mvn clean compile` and launch `org.jecrcuniversity.Main` in your IDE with JDK 25. The expected application messages for these edits are:

```text
Eager A Created
Order Placed
```

`Payment Done` would require a call to `pay()`. The current `placeOrder()` method only prints its own message. The checked-in `target/classes` files are previous build outputs, so use a clean build when switching examples.

### 2. Observe a Spring-managed cycle

In `A.java`, **replace** the remaining no-argument constructor with the constructor below. Keep `B(A a)` as the only constructor in `B`. Leave both classes registered as components.

```java
public A(B b) {
    this.b = b;
}
```

Build and run again. The constructors are valid Java, so compilation can succeed. During context startup, Spring must obtain `B` to create `A`, then obtain `A` to create `B`. Look for `BeanCurrentlyInCreationException` in the cause chain. There is no need to call `showA()` to encounter this dependency problem.

### 3. Defer one lookup with a proxy

Replace `A(B b)` with the `@Lazy` version shown in the source comments. Keep `B(A a)` and make the following method call only after startup.

```java
public A(@Lazy B b) {
    this.b = b;
    System.out.println("Lazy A Created");
}

public void showA() {
    System.out.println("Inside A");
    b.showB();
}
```

Replace the existing `showA()` body with the one above. In `Main`, after creating the context, call `context.getBean(A.class).showA();`. After construction, the two method calls print `Inside A` followed by `Inside B`. `B.showB()` only prints a message, so the invocation ends there.

**Design question.** Does each class actually need the other? In this source, `PaymentService.pay()` only prints a message and never uses its `orderService` field. If the intended workflow is “placing an order triggers payment,” one simple design is for `OrderService` to receive `PaymentService` and call `pay()`, with no reference back from payment to order. That removes the cycle from the design itself.

## Quick revision

| Question | Answer |
| --- | --- |
| What fails first in the checked-in source? | Compilation of `A.java`, because it defines two `A()` constructors. |
| Why can startup fail before `getBean(...)` runs? | Creating `AnnotationConfigApplicationContext` also creates and wires eager singleton beans. |
| Does a private field such as `B b` automatically request injection? | A field declaration alone creates storage for a reference. A constructor parameter or an injection annotation tells Spring to supply the dependency. |
| Why does `A(@Lazy B b)` help in exercise 3? | `A` can finish construction using a proxy. A later call through the proxy can reach the real `B`. |

[Module source at commit `1605819`](https://github.com/Payanshi2006/Training_Modules/tree/160581919660a71aead7f674200402619e20e158/ConceptCircularDependency) · [Spring dependency injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) · [Spring constructor selection](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html) · [Spring `@Lazy` reference](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/context/annotation/Lazy.html)
