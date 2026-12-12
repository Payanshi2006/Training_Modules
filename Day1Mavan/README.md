# Day 1 · Java and Maven basics

This program prints a greeting and counts from 1 to 5. Run it once and look at the first line. **Why does the first number appear right after the greeting?** The answer is in the two print statements in [Main.java](src/main/java/org/example/Main.java).

[Trace the loop](#trace-the-loop) · [Debug in IntelliJ IDEA](#debug-in-intellij-idea) · [Read the POM](#read-the-pom) · [Build with Maven](#build-with-maven)

## Run the program

Open a terminal in the **`Training_Modules` repository root**. All commands below start there. With a JDK installed, Java can compile and run this single source file in memory. This command was tested with JDK 21.

```sh
java Day1Mavan/src/main/java/org/example/Main.java
```

### Console output

```text
Hello and welcome!i = 1
i = 2
i = 3
i = 4
i = 5
```

The greeting uses `printf` with no line break. The first `println` writes `i = 1` at the current position and **then** ends the line. To put the greeting on its own line, replace the first print statement with `System.out.printf("Hello and welcome!%n");`. The `%n` format specifier inserts a line break for your operating system.

## Trace the loop

Here is the program with the IntelliJ tip comments omitted.

```java
package org.example;

public class Main {
    public static void main(String[] args) {
        System.out.printf("Hello and welcome!");

        for (int i = 1; i <= 5; i++) {
            System.out.println("i = " + i);
        }
    }
}
```

| Code | What Java does |
| --- | --- |
| `package org.example;` | Gives the class its full name, `org.example.Main`. Its folder under `src/main/java` is `org/example`. |
| `public static void main(String[] args)` | Starts the program. `public` makes the method accessible, `static` lets Java call it without creating a `Main` object, and `void` means it returns no value. `args` holds command-line arguments. |
| `int i = 1` | Creates an integer counter once, before the first check. |
| `i <= 5` | Checks whether to run the body. The `=` in `<=` includes 5. |
| `"i = " + i` | Joins the text and the current number to form a string such as `i = 3`. |
| `i++` | Adds 1 after each pass, then Java checks the condition again. |

```mermaid
flowchart TD
    A["Print the greeting"] --> B["Set i to 1"]
    B --> C{"Is i at most 5?"}
    C -->|Yes| D["Print the current value"]
    D --> E["Add 1 to i"]
    E --> C
    C -->|No| F["End the program"]
    classDef check fill:#fff0cd,stroke:#a86b15,color:#533408
    classDef output fill:#e0f1ff,stroke:#28719d,color:#163c59
    class C check
    class A,D output
```

**Five loop iterations, six condition checks.** When `i` is 5, the condition is still true. Java prints 5 and increments the counter to 6. The sixth check fails, so the loop ends before 6 can be printed.

## Debug in IntelliJ IDEA

1. Open `Main.java`. Click the left margin beside `System.out.println("i = " + i);` to set a breakpoint.
2. Click the run icon beside `main` and choose **Debug**. Execution pauses just before the first number is printed. Check **Variables** for `i = 1`.
3. Choose **Step Over** to execute the print statement. Check the console for the greeting and first number on the same line.
4. Choose **Resume Program** to reach the breakpoint again. Watch `i` change on each visit. After the fifth visit, resume once more to finish.

**Try a prediction.** Change only `i <= 5` to `i < 5`. How many times will the breakpoint be reached?

<details>
<summary>Check your answer</summary>

Four times. The loop prints 1, 2, 3, and 4. When the counter reaches 5, the condition `5 < 5` is false.

</details>

## Read the POM

Maven is a Java build tool. Its **Project Object Model** (POM) describes the project and the settings Maven uses to build it. This module contains two files to study.

| File | Purpose |
| --- | --- |
| [pom.xml](pom.xml) | Identifies the module, names its parent, and configures the compiler. |
| [Main.java](src/main/java/org/example/Main.java) | Contains the Java instructions that produce the console output. |

### What the Maven settings mean

| Setting | Value in this project | Meaning |
| --- | --- | --- |
| `modelVersion` | `4.0.0` | Version of the POM format. |
| Parent | `org.example:IntelliJDebuggingDemo:1.0-SNAPSHOT` | The parent POM supplies shared project settings. |
| `groupId` | `org.example` | Project group inherited from the parent. |
| `artifactId` | `Day2Mavan` | Maven's name for this module. The GitHub folder is spelled `Day1Mavan`. |
| `version` | `1.0-SNAPSHOT` | Development version inherited from the parent. |
| `maven.compiler.source` | `23` | Java language level requested for the Maven build. |
| `maven.compiler.target` | `23` | Java class file version the compiler should produce. |
| `project.build.sourceEncoding` | `UTF-8` | Character encoding used to read source files. |

The module's Maven coordinates are **`org.example:Day2Mavan:1.0-SNAPSHOT`**. The program uses standard Java classes, so its POM declares no extra libraries.

## Build with Maven

### Where Maven looks for the parent

The child POM inherits settings from [DemoMaven/pom.xml](../DemoMaven/pom.xml). The child omits `<relativePath>`, so Maven first checks `../pom.xml` relative to `Day1Mavan`. That points to the repository root. The matching POM lives one folder deeper, in `DemoMaven`.

The parent's `<modules>` list tells Maven which folders to build together. This is called **aggregation**. Its entry for `Day2Mavan` points to `DemoMaven/Day2Mavan`, but the actual folder is `Day1Mavan` alongside `DemoMaven`. Installing the parent separately lets Maven find it by its coordinates while keeping the existing folder layout.

```mermaid
flowchart TD
    A["DemoMaven/pom.xml"] -->|"Install the parent only"| B["Local Maven repository"]
    B -->|"Supply parent settings"| C["Build Day1Mavan"]
    D["Day1Mavan/pom.xml"] -->|"Supply compiler settings"| C
    E["Main.java"] -->|"Supply source code"| C
    C --> F["Compiled Main.class"]
    F -->|"Run with java"| G["Console output"]
    F -->|"Package with Maven"| H["Day2Mavan-1.0-SNAPSHOT.jar"]
    classDef build fill:#e0f1ff,stroke:#28719d,color:#163c59
    classDef result fill:#ddf4e7,stroke:#337753,color:#173d2d
    class B,C build
    class G,H result
```

### Commands from the repository root

Use **JDK 23** for the configured Maven build. Check both versions below, since Maven and your terminal can use different JDKs.

```sh
java -version
mvn -version
mvn -N -f DemoMaven/pom.xml install
mvn -f Day1Mavan/pom.xml clean package
java -cp Day1Mavan/target/classes org.example.Main
```

| Command or option | What it does here |
| --- | --- |
| `-f` | Selects the POM to use from the repository root. |
| `-N` with `install` | Saves just the parent POM in the local Maven repository and skips its listed submodule. |
| `clean package` | Clears previous build output, compiles the source, runs any tests, and creates `Day1Mavan/target/Day2Mavan-1.0-SNAPSHOT.jar`. |
| `java -cp` | Tells Java where to find the compiled classes, then runs `org.example.Main`. |

If Maven reports **Non-resolvable parent POM**, check that the parent install command succeeded. If it reports **invalid target release: 23**, check the JDK shown by `mvn -version`. The direct source command works on JDK 21 because this program uses basic Java syntax and the source launcher reads the Java file independently of the POM.

## References

- [Day1Mavan source used for these notes](https://github.com/Payanshi2006/Training_Modules/tree/8711583c3b37eaed599815e1c2c7c1511d048190/Day1Mavan)
- [Apache Maven guide to POM inheritance and aggregation](https://maven.apache.org/guides/introduction/introduction-to-the-pom.html)
- [Apache Maven build lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [Oracle Java source-file launcher](https://docs.oracle.com/en/java/javase/23/docs/specs/man/java.html#using-source-file-mode-to-launch-source-code-programs)
- [IntelliJ IDEA debugging tutorial](https://www.jetbrains.com/help/idea/debugging-your-first-java-application.html)
