# Spring bean lifecycle with `CartService`

Why does `cart.getValue(1)` return `Rahul` when the constructor creates an empty map? Spring calls `start2()` after constructing the cart, and that method adds the entry. Whether Spring later calls `stop()` depends on the bean’s scope. This console application lets you follow both decisions in the source.

**Before running the example**, open `CartService.java`. The checked-in annotation is `@Scope("Prototype")` with a capital `P`. Spring’s built-in scope name is `prototype`, and this project registers no custom scope named `Prototype`. With the original spelling, looking up the cart fails before `Rahul` can print. The walkthrough below uses the lowercase spelling in a local practice copy.

[Project files](#project-files) · [Trace a cart](#trace-a-cart-from-creation-to-lookup) · [Compare scopes](#singleton-and-prototype) · [Other lifecycle hooks](#other-lifecycle-hooks-in-the-source) · [Run the example](#run-the-example) · [Revision questions](#revision-questions)

## Project files

| File | Role in the example |
| --- | --- |
| [pom.xml](./pom.xml) | Maven targets Java **25**. `spring-context` **7.0.8** supplies the container and component scanning. `jakarta.annotation-api` **3.0.0** supplies `@PostConstruct` and `@PreDestroy`. |
| [Main.java](./src/main/java/com/jecrc/Main.java) | Starts the context, requests a `CartService`, prints `cart.getValue(1)` and closes the context. The order and payment demonstration is commented out here. |
| [AppConfig.java](./src/main/java/com/jecrc/AppConfig.java) | `@Configuration` marks the configuration class. `@ComponentScan("com.jecrc")` tells Spring where to discover components. The `@Bean` factory method examples are commented out. |
| [CartService.java](./src/main/java/com/jecrc/CartService.java) | The main lifecycle example. It owns a `Map<Integer, String>`, receives its bean name and context, adds entries during initialization and defines a cleanup method. |
| [OrderService.java](./src/main/java/com/jecrc/OrderService.java) and [PaymentService.java](./src/main/java/com/jecrc/PaymentService.java) | A second example of constructor injection. Spring supplies `PaymentService` to the `OrderService` constructor. Calling `placeOrder()` calls `pay()` before printing `Order Placed`. |
| [UserService.java](./src/main/java/com/jecrc/UserService.java) | A second example of `BeanNameAware` and `ApplicationContextAware`. Its `@Component("UserService")` annotation is commented out, so component scanning skips it in the current configuration. |

## Trace a cart from creation to lookup

A **bean** is an object that Spring creates and manages. A **lifecycle callback** is a method that Spring calls at a particular stage. In this example, Spring calls `start2()` automatically. `Main` makes the later call to `getValue(1)`.

```mermaid
sequenceDiagram
    participant Main
    participant Spring as Spring context
    participant Cart as CartService
    Main->>Spring: Get the prototype cart
    Spring->>Cart: Run the constructor
    Spring->>Cart: setBeanName and setApplicationContext
    Spring->>Cart: Run start2 after construction
    Note over Cart: Map now holds 1 = Rahul and 2 = Rajesh
    Spring-->>Main: Return the initialized cart
    Main->>Cart: getValue(1)
    Cart-->>Main: Rahul
    Main->>Spring: Close the context
```

| Stage | What happens to this cart |
| --- | --- |
| 1. Discover | `new AnnotationConfigApplicationContext(AppConfig.class)` scans `com.jecrc`. The `@Component` on `CartService` gives it the default bean name `cartService`. With `@Scope("prototype")`, a lookup requests a new instance. |
| 2. Construct | The constructor creates an empty `HashMap` and prints `Cart Service Constructor Created`. |
| 3. Supply container information | Spring calls `setBeanName(String)` and then `setApplicationContext(ApplicationContext)`. The cart prints its bean name and the Java class of the context. The second line is labelled “Application Context Name” in the code, although the value it prints comes from `getClass()`. |
| 4. Initialize | Spring calls `start2()` because it carries `@PostConstruct`. The method prints `Now Bean is Ready` and puts `1 → Rahul` and `2 → Rajesh` into the map before Spring returns the cart. |
| 5. Use | `Main` calls `getValue(1)`, which returns `mp.get(1)`. `Main` prints the returned string. The separate `addToCart()` method only prints `Added to Cart...` and is never called by `Main`. |
| 6. Close | `Main` calls `context.close()`. For a managed singleton cart, Spring invokes `@PreDestroy stop()`, which clears the map. For a prototype cart, responsibility for cleanup belongs to the caller. |

## Singleton and prototype

A scope answers two questions in this project: “What does the next lookup return?” and “Who cleans up the cart?”

| `CartService` setting | When Spring creates it | Two lookups in one context | When the context closes |
| --- | --- | --- | --- |
| Default singleton, with `@Scope` removed | During context startup with the current eager configuration | Both return the same cart and the same map | Spring calls `stop()` and the cart clears its map. |
| `@Scope("prototype")` | Each time the cart is requested | Each returns a new cart with its own initialized map | Spring leaves cleanup to the caller. |
| `@Scope("Prototype")` as checked in | The cart lookup cannot resolve the scope | The first lookup fails with an error such as `No Scope registered for scope name 'Prototype'`. | The original `Main` exits the normal path before reaching `context.close()`. |

```mermaid
flowchart TD
    A["Request CartService"] --> B{"Scope name"}
    B -->|singleton| C["Reuse the cart in this context"]
    B -->|prototype| D["Create and initialize a new cart"]
    B -->|Prototype| E["Lookup fails: unknown scope"]
    C --> F["Context close calls stop()"]
    D --> G["Caller owns cleanup"]
```

`@Lazy` is also shown in a comment in `CartService`. On a singleton, lazy initialization can defer creation until the bean is needed. Scope controls how many instances Spring supplies. In this example, enabling `@Lazy` on a singleton still gives both lookups the same cart. [Spring bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)

## Other lifecycle hooks in the source

| Mechanism | Initialization | Destruction | How it appears here |
| --- | --- | --- | --- |
| Jakarta annotations | `@PostConstruct` on `start2()` | `@PreDestroy` on `stop()` | Both annotations are active. The method names are chosen by the author. Scope determines whether Spring takes care of destruction. |
| Spring interfaces | `InitializingBean.afterPropertiesSet()` | `DisposableBean.destroy()` | Shown in comments in `CartService`. To try either, both the interface declaration and its method implementation must be active. |
| `@Bean` configuration | `initMethod = "start"` | `destroyMethod = "stop"` | `getCartBean()` in `AppConfig` shows this alternative in comments. The ordinary `start()` method already exists, but the active configuration does not register it as an initialization hook. |

**Why are there two methods that print `Now Bean is Ready`?** Both `start()` and `start2()` populate the map. In the scanned component, only `start2()` has an active initialization hook. If you try the factory-method version in a practice copy, choose a single registration for the cart. Enabling `getCartBean()` alongside `@Component` registers two `CartService` beans and makes a type-only lookup ambiguous. [Spring lifecycle callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)

`AppConfig` also shows commented `@Bean` methods for the string `hello from Bean` and the integer `54`. `demo()` is an ordinary method. It prints `Demo.....` when explicitly called. The `getBean(...)` and `demo()` calls for these examples are commented out in `Main`.

## Run the example

1. Open the `ConceptSpringLifeCycle` folder containing `pom.xml`. Use JDK **25** and Maven. Check the Java version Maven uses with `mvn -version`.
2. In a local practice copy, change `@Scope("Prototype")` to `@Scope("prototype")` in `CartService.java`.
3. Run `mvn clean compile` from the module folder. In your IDE, launch `com.jecrc.Main` with the module’s Maven dependencies on the classpath. Its `static void main()` entry point uses Java 25’s supported no-argument form.

For the corrected prototype scope, the **expected application output** from the source is:

```text
Cart Service Constructor Created
Bean Name is: cartService
Application Context Name is: class org.springframework.context.annotation.AnnotationConfigApplicationContext
Now Bean is Ready
Rahul
```

**Try the same program as a singleton.** Remove the `@Scope` annotation and run again. Creation now happens during startup. After `Rahul`, expect one more application line from `stop()`:

```text
Bean is getting destroy
```

**Check object identity.** In either run, insert these lines immediately before the existing `context.close()`. A second prototype lookup prints the creation callbacks again and the comparison prints `false`. In singleton scope it prints `true`.

```java
CartService secondCart = context.getBean(CartService.class);
System.out.println(cart == secondCart);
```

## Revision questions

| Question | Answer |
| --- | --- |
| Who calls `start2()`? | Spring calls it during initialization because it is annotated with `@PostConstruct`. |
| What would `cart.getValue(2)` return after initialization? | `Rajesh`. The same initialization method inserts both entries. |
| What do the two `Aware` interfaces supply? | `BeanNameAware` supplies the bean’s registered name. `ApplicationContextAware` supplies the context that owns the bean. |
| Why can a prototype print `Now Bean is Ready` without printing the cleanup message? | Spring initializes each prototype it supplies. The caller is responsible for cleanup after receiving it. |
| Why does the order example print `Payment created` first if enabled? | `OrderService.placeOrder()` calls `paymentService.pay()` before its own print statement. |

[Project source at commit `331b4be`](https://github.com/Payanshi2006/Training_Modules/tree/331b4bea609bafbfcdd0c79a9c1236b5bec30a0d/ConceptSpringLifeCycle) · [Spring guidance on `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html)
