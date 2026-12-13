# DemoMaven · Java debugging in IntelliJ IDEA

How can five marks between 0 and 100 produce an average of **320**? In this project, you can pause Java just before it prints the answer, inspect two calculations, and find the reason.

The folder contains **15 small Java programs**. Each has its own `main` method, so you can run one example at a time.

[Run the examples](#run-the-examples) · [Find the average bug](#find-the-average-bug) · [Breakpoints](#breakpoints) · [Watches and logpoints](#watches-and-logpoints) · [Call stack](#call-stack) · [HotSwap](#hotswap) · [Calculator](#calculator) · [Maven setup](#maven-setup)

## Run the examples

Open a terminal inside `Training_Modules/DemoMaven`. These commands run the source files directly with the JDK. The examples were checked with JDK 21.

```sh
java src/main/java/org/example/Main.java
java src/main/java/org/example/Program3.java
```

[Main.java](src/main/java/org/example/Main.java) prints `Hello`. When the second program asks for marks, enter `80 70 90 60 100` and press Enter. Java's `Scanner` reads the five numbers one at a time.

### Start a debugging session

1. In IntelliJ IDEA, choose **File → New → Project from Existing Sources**, select `DemoMaven`, and choose **Create project from existing sources**. Select a JDK for the project.
2. Check that `src/main/java` is a source folder. If needed, right-click it and choose **Mark Directory As → Sources Root**.
3. Open [Program3.java](src/main/java/org/example/Program3.java#L30). Click the left margin beside the first `printf` that prints an average, on line 30. The red dot marks a **breakpoint**, a place where the debugger pauses before executing the line.
4. Click the run icon beside `main`, choose **Debug**, and enter the five marks in the console. Open **Variables** when the program pauses.

## Find the average bug

At the breakpoint, both calculations have finished. Expand the `marks` array and check the values of `actualAverage` and `expectedAverage`.

| Variable | Calculation for these marks | Value |
| --- | --- | ---: |
| `actualAverage` | `80 + 70 + 90 + 60 + (100 / 5.0)` | 320.00 |
| `expectedAverage` | `(80 + 70 + 90 + 60 + 100) / 5.0` | 80.00 |

**Division has higher precedence than addition.** In the first expression, Java divides only the last mark by five. In the second, parentheses make Java add all five marks first. The program deliberately prints both results so you can compare them.

```java
double expectedAverage =
        (marks[0] + marks[1] + marks[2] + marks[3] + marks[4]) / 5.0;
```

As a quick check, an average must fall between the smallest and largest values. Here that range is 60 to 100. You can reject 320 before reading the formula.

### How input validation works

```mermaid
flowchart TD
    A["Ask for the next mark"] --> B{"Numeric input?"}
    B -->|No| C["Report invalid input and stop"]
    B -->|Yes| D["Read the value into the array"]
    D --> E{"Finite and within 0 to 100?"}
    E -->|No| F["Report invalid mark and stop"]
    E -->|Yes| G{"Five marks collected?"}
    G -->|No| A
    G -->|Yes| H["Calculate and print both averages"]
    classDef error fill:#feebe6,stroke:#b94a39,color:#672b20
    classDef success fill:#e1f5e8,stroke:#24774b,color:#17452e
    class C,F error
    class H success
```

| Try this input | What happens |
| --- | --- |
| `80 abc` | `hasNextDouble()` fails on the second token. The program prints an input error and returns. |
| `80 105` | The second mark exceeds 100. The program stops before calculating an average. |
| `80 NaN` | `Double.isFinite()` rejects the special value. It also rejects infinity. |
| `0 100 0 100 0` | Both boundaries are valid. The correct average is `40.00`. |

## Breakpoints

Use **Step Over** to execute the current line, **Step Into** to follow a method call, and **Step Out** to finish that method and return to its caller. **Resume Program** runs until another breakpoint is reached or the program ends.

### Inspect a calculation

| Example | Where to pause | What to check |
| --- | --- | --- |
| [exampleBreakPoint1.java](src/main/java/org/example/exampleBreakPoint1.java#L7) | `int sum=a+b;` | Before the line, `a = 10` and `b = 20`. Step over it to see `sum = 30`. The final print calculates `a+b` again. |
| [exampleBreakPoint2.java](src/main/java/org/example/exampleBreakPoint2.java#L7) | `if(rem == 0)` | With `num = 7`, the remainder is 1. Java takes the odd branch. |
| [Program2.java](src/main/java/org/example/Program2.java#L17) | `if (isEven(number))` | Step into `isEven`. It uses `number % 2` to get the remainder and returns a boolean. Try `8`, `0`, and `-3`. The first two are even and the last is odd. |

### Pause only when a condition is true

Right-click a breakpoint and enter a Java boolean expression in **Condition**. A conditional breakpoint controls when the debugger pauses. The program still executes every loop iteration.

| Example | Breakpoint location | Condition | When it pauses |
| --- | --- | --- | --- |
| [exampleConditionalBreak1.java](src/main/java/org/example/exampleConditionalBreak1.java#L6) | The print statement inside the loop | `i == 7` | Once, just before printing 7. The loop counts from 1 through 10. |
| [exampleConditionalBreak2.java](src/main/java/org/example/exampleConditionalBreak2.java#L8) | `if(curr == 40)` | `curr == 40` | At `i = 3`, the fourth element of `{16, 20, 30, 40, 50}`. |

The second breakpoint belongs on the `if` line because the previous line has already assigned `curr`. The first array index is 0.

## Watches and logpoints

A **watch** shows an expression's value when execution is paused. In the **Variables** pane, select **Add to Watches** or add an expression directly. A **logpoint** prints a message as execution continues.

### Watch expressions

- In [exampleWatchVar1.java](src/main/java/org/example/exampleWatchVar1.java#L10), pause on the first print statement. Watch `sum` and `a - b`. The stored sum is `30`, while the last line prints `-10` because it evaluates subtraction.
- In [exampleWatch2.java](src/main/java/org/example/exampleWatch2.java#L9), pause at the first `if`. Watch `a >= b && a >= c` and `b >= a && b >= c`. Both are false for `10, 20, 30`, so the final branch prints `30 is the greatest number`. The `&&` operator requires both comparisons to be true.

### Log a running total

In [ExampleLogPoint2.java](src/main/java/org/example/ExampleLogPoint2.java#L9), add a breakpoint on line 9, just after the addition. Open its settings, clear **Suspend**, and enable **Evaluate and log** with this expression.

```java
"index=" + i + ", value=" + num[i] + ", total=" + total
```

| Index | Value added | Total before addition | Total at the logpoint |
| ---: | ---: | ---: | ---: |
| 0 | 10 | 0 | 10 |
| 1 | 20 | 10 | 30 |
| 2 | 30 | 30 | 60 |

The extra messages appear alongside the program's existing output. Move the logpoint up to line 8 to observe the **before** column. For a simpler exercise, log `"i=" + i` on the print line in [exampleLogpoint1.java](src/main/java/org/example/exampleLogpoint1.java#L6). You should see values 1 through 5.

## Call stack

Each active method call has a **stack frame** containing its current position and local variables. In [exampleCallStack1.java](src/main/java/org/example/exampleCallStack1.java#L11), step into `displayMessage()`. After it prints two lines, control returns to `main` and the program prints `Program finished`.

In [exampleCallStack2.java](src/main/java/org/example/exampleCallStack2.java#L5), pause on the print statement inside `methodC()`. Read the **Frames** pane from the top down.

```mermaid
sequenceDiagram
    participant M as main
    participant B as methodB
    participant C as methodC
    M->>B: Call methodB()
    B->>C: Call methodC()
    Note over C: Pause before printing
    C-->>B: Return after printing
    B-->>M: Return to main
    Note over M: Print Program Finished
```

| Frame | Why it is present |
| --- | --- |
| `methodC()` | Execution is paused here. |
| `methodB()` | It called `methodC()` and is waiting for it to return. |
| `main()` | It called `methodB()` directly. |

**Why is `methodA()` missing?** The class defines it, but this run never calls it. As an exercise, change the call inside `main` to `methodA();` and predict which frame appears between `methodB()` and `main()`.

## HotSwap

**HotSwap** reloads a changed method body into a running JVM. Try it in [exampleHotCode1.java](src/main/java/org/example/exampleHotCode1.java#L8).

1. Run the original program. `calculate(10, 20)` returns `30`.
2. Start a debug session with a breakpoint on `int result=calculate(10,20);`. Pause **before** the call.
3. In `calculate`, change `return a+b;` to `return a*b;`. Recompile the class and accept the HotSwap reload prompt.
4. Resume. The next call uses multiplication and prints `result 200`.

The timing matters because the program calls `calculate` only once. If the call has already returned, reloading its code leaves the stored result at 30. Standard JVM HotSwap supports method-body edits. Changes to method signatures generally require a restart.

## Calculator

[CopilotDebugDemo.java](src/main/java/org/example/CopilotDebugDemo.java#L18) reads two `double` values with `Scanner`. Pause at the multiplication line and compare `first + second` with `first * second`. The checked-in multiplication expression uses `*`.

| Inputs | Addition | Subtraction | Multiplication | Division |
| --- | ---: | ---: | ---: | --- |
| `12 3` | 15.0 | 9.0 | 36.0 | 4.0 |
| `12 0` | 12.0 | 12.0 | 0.0 | `undefined (cannot divide by zero)` |

The explicit `second == 0` check produces the message in the last cell. A useful way to review an AI-generated calculator is to choose inputs where each operation gives a different answer, then test the zero branch separately.

## Maven setup

The [POM](pom.xml) identifies the project as `org.example:IntelliJDebuggingDemo:1.0-SNAPSHOT`. It sets the Java source and target levels to 23 and the source encoding to UTF-8.

| Setting | Effect in this repository |
| --- | --- |
| `<packaging>pom</packaging>` | Maven treats this project as a parent or aggregator. Its default lifecycle skips compilation and JAR creation for the Java examples in this folder. |
| `<module>Day2Mavan</module>` | Maven looks for `DemoMaven/Day2Mavan/pom.xml`. The [matching child POM](../Day1Mavan/pom.xml) is in the sibling folder `Day1Mavan`, so a recursive build can report a missing child module. |
| `src/main/java` | The examples use standard Java APIs. Running an individual source file works independently of Maven's module lookup. |

Two additional files, [Demo.java](src/main/java/org/example/Demo.java) and [controllerHello.java](src/main/java/controller/controllerHello.java), declare empty classes. Neither has a `main` method.

## References

- [DemoMaven source for these notes](https://github.com/Payanshi2006/Training_Modules/tree/3090b34073df84db2f66f52b8e0c122b7d95d4df/DemoMaven)
- [IntelliJ IDEA breakpoints and logging](https://www.jetbrains.com/help/idea/using-breakpoints.html)
- [Stepping through Java code](https://www.jetbrains.com/help/idea/stepping-through-the-program.html)
- [Inspecting frames, variables, and watches](https://www.jetbrains.com/help/idea/examining-suspended-program.html)
- [Reloading classes with HotSwap](https://www.jetbrains.com/help/idea/altering-the-program-s-execution-flow.html)
- [Apache Maven build lifecycle and packaging](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
