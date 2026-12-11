# Spring XML Configuration

This Spring Core console project answers a simple question. **Who calls `UserService.init()` when `Main` never calls it?** The answer is in the XML. It tells Spring which Java objects to create and which methods to call when the application starts and closes.

The default run demonstrates the lifecycle of `UserService`. The module also contains an order service and two payment implementations. The [payment exercise](#place-an-order-with-upi) shows how to connect them using one XML bean definition.

## How the XML files fit together

A **bean** is a Java object managed by Spring. The **application context** is the container that reads bean definitions, creates the objects, and lets the application look them up. Giving the container responsibility for creating these objects is called **inversion of control** (IoC).

```mermaid
flowchart TD
    M["Main.java"] -->|opens| A["AppConfig.xml"]
    A -->|imports| B["bean.xml"]
    A -->|imports| C["beans2.xml"]
    B -->|registers| U["upiPaymentService"]
    C -->|registers| S["userService"]
    classDef config fill:#e6f2ff,stroke:#286698,color:#112e49
    classDef bean fill:#e2f4e7,stroke:#36814b,color:#173b25
    class A,B,C config
    class U,S bean
```

| File | What to look for |
| --- | --- |
| [pom.xml](pom.xml) | Maven builds the module for Java 25 and supplies the `spring-context` dependency, version `7.0.8`. |
| [Main.java](src/main/java/com/jecrc/Main.java) | Opens a `ClassPathXmlApplicationContext`, looks up `UserService` by type, then closes the context. |
| [AppConfig.xml](src/main/resources/AppConfig.xml) | Imports `bean.xml` and `beans2.xml`. Both contribute bean definitions to the same context. |
| [bean.xml](src/main/resources/bean.xml) | Registers `upiPaymentService`. Its comments contain more examples of wiring beans. |
| [beans2.xml](src/main/resources/beans2.xml) | Registers `userService` and names its initialization and cleanup methods. |

The three Spring XML files live in `src/main/resources`. Maven copies them to the runtime classpath. That is why `Main` can open `"AppConfig.xml"` by filename and why the two imports can use paths relative to that file.

## Follow one bean from startup to shutdown

Here is the active definition from `beans2.xml`, formatted for readability.

```xml
<bean id="userService"
      class="com.jecrc.UserService"
      init-method="init"
      destroy-method="cleanUp"/>
```

```mermaid
sequenceDiagram
    participant M as Main
    participant C as Spring context
    participant U as UserService
    M->>C: Open AppConfig.xml
    C->>U: Call constructor
    C->>U: Call init()
    M->>C: getBean(UserService.class)
    C-->>M: Return the existing instance
    M->>C: close()
    C->>U: Call cleanUp()
```

| Expected console line | Why it appears |
| --- | --- |
| `UserService Created` | The constructor runs when the context starts. The default scope is singleton, and Spring creates this bean eagerly. |
| `Post Construct Phase` | After construction, Spring calls the method named by `init-method`. |
| `Pre Destroy phase` | Closing the context tells Spring to call the method named by `destroy-method`. |

The call to `getBean(UserService.class)` adds no console line. Spring returns the singleton it already created. The messages come from ordinary Java methods in [UserService.java](src/main/java/com/jecrc/UserService.java). Their names are connected to the lifecycle through XML.

## Place an order with UPI

[OrderService.java](src/main/java/com/jecrc/OrderService.java) requires a [PaymentService](src/main/java/com/jecrc/Payment/PaymentService.java) in its constructor. `PaymentService` is an interface with one method, `pay()`. [UpiPaymentService](src/main/java/com/jecrc/Payment/UpiPaymentService.java) and [CardPaymentService](src/main/java/com/jecrc/Payment/CardPaymentService.java) each implement it. Both simulate a payment by printing a message.

The checked-in XML already registers the UPI implementation. The order bean and the call to `placeOrder()` are commented out, so the default run prints only the lifecycle messages.

1. Add this definition inside the existing `<beans>` element in `bean.xml`. The `ref` must match the active UPI bean ID exactly.

   ```xml
   <bean id="orderService" class="com.jecrc.OrderService">
       <constructor-arg ref="upiPaymentService"/>
   </bean>
   ```

2. In `Main.java`, add these lines between the `UserService` lookup and `context.close()`.

   ```java
   OrderService order = context.getBean("orderService", OrderService.class);
   order.placeOrder();
   ```

3. Run the application again. `placeOrder()` calls `paymentService.pay()` first and then prints its own message. These two lines now appear between initialization and cleanup.

   ```text
   Paying via UPI
   Order Placed
   ```

This is **constructor dependency injection**. Spring passes its UPI object to the constructor. `OrderService` only needs to know the interface. To try card payment, enable the existing `cardPaymentService` definition and change the exercise's `ref` to `cardPaymentService`. The first payment line becomes `Paying via Card`. The same `OrderService` code works with either implementation.

## Reading the other examples in bean.xml

These are separate teaching examples. Some comments describe earlier versions of the Java classes. Use the matching row below when trying one.

| Concept | How it works in this module |
| --- | --- |
| Bean ID and aliases | `id="orderService"` gives the bean a lookup name. The commented `name="orderServiceBean,orderServiceBean1,orderServiceBean2"` gives it three aliases. Adding that attribute to the working order definition lets any alias retrieve the same order singleton. |
| Lookup by name or type | `getBean("orderService", OrderService.class)` asks for a particular bean and checks its type. `getBean(UserService.class)` asks Spring to choose a matching bean by type. |
| Primary candidate | The UPI definition has `primary="true"`. With both UPI and card registered, a single-bean lookup by `PaymentService.class` selects UPI. An explicit `ref="cardPaymentService"` still selects card. |
| Literal constructor arguments | `value="UPI"` and `value="3"` supply data. `index="0"` and `index="1"` identify the first and second constructor parameters. Spring can convert text to the required type. This older example needs a concrete class with a matching constructor. The current `PaymentService` is an interface, and the active XML uses the ID `upiPaymentService`. |
| Setter injection | `<property name="paymentServiceBean" ref="…"/>` means “call `setPaymentServiceBean(...)` with this bean.” The setter is commented out, and the current order class requires a constructor argument. A setter-only version would need a usable construction path, the setter, and a registered payment bean ID. |
| Injecting a list | The commented `<constructor-arg name="usernames">` contains a `<list>` of four string values. To try it, restore the `List<String>` constructor and getter in `UserService` and give the example a separate bean ID. For its one-argument constructor, `index="0"` also works without Java parameter-name metadata. With two user beans, change the original lookup to `getBean("userService", UserService.class)` and retrieve the list example by its new ID. |
| Singleton and prototype | The active `userService` is a singleton, so repeated lookups in this context return the same instance. The list example uses `scope="prototype"`, which creates a fresh object on each lookup. Spring calls initialization callbacks on prototypes when configured. The caller handles their cleanup. |

**XML and Java configuration.** [AppConfig.java](src/main/java/com/jecrc/AppConfig.java) shows `@Configuration` and `@ComponentScan`. The matching `AnnotationConfigApplicationContext` line in `Main` is commented out. Switching to that line alone would leave the XML-defined services unregistered because these service classes have no component annotations and the Java configuration does not import the XML.

## Run the default example

From the repository root, enter the module and check that Maven reports **Java 25**. The source uses the Java 25 entry point `static void main()`.

```sh
cd ConceptXMLConfiguration
mvn -version
mvn clean compile dependency:copy-dependencies
```

Launch `com.jecrc.Main` using the command for your system.

| System | Command |
| --- | --- |
| Windows PowerShell or Command Prompt | `java -cp "target/classes;target/dependency/*" com.jecrc.Main` |
| macOS or Linux | `java -cp "target/classes:target/dependency/*" com.jecrc.Main` |

In an IDE, import the module's `pom.xml` as a Maven project, select JDK 25, and run `Main`. To check your result, compare its three application messages with the [lifecycle table](#follow-one-bean-from-startup-to-shutdown).

## Further reading

- [Module source at the revision used for these notes](https://github.com/Payanshi2006/Training_Modules/tree/8f5d294532832819558f63c95c6388853e707a97/ConceptXMLConfiguration)
- [Spring reference guide to the IoC container and XML configuration](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)
- [Spring reference guide to constructor and setter injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring reference guide to bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)
- [Spring reference guide to lifecycle callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)
