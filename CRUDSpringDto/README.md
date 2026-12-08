# CRUDSpringDto · Student CRUD API

This Spring Boot project lets a client create, read, update and delete student records. It supports two ways to delete a student. A **soft delete** hides the student from the active list while keeping the database row. A **hard delete** removes the row.

**Stack** · Java 25 · Spring Boot 4.1.0 · Spring MVC · Spring Data JPA · Jakarta Validation · MySQL

The examples follow Asha, a student whose subject changes from Physics to Chemistry. Follow her record to see how a JSON request becomes a Java object, which fields the service saves, and what Postman receives in response.

![Student API architecture. Postman sends an HTTP request to the controller. The service calls the repository to read or write a student in MySQL.](./dto-diagrams/01-student-api-architecture.png)

| Understand the project | Follow the code | Try it yourself |
| --- | --- | --- |
| [Project layers](#project-layers) | [Creating a student](#creating-a-student) | [Run the project](#run-the-project) |
| [The entity and the four DTOs](#the-entity-and-the-four-dtos) | [Request validation](#request-validation) | [Postman walkthrough](#postman-walkthrough) |
| [Endpoint reference](#endpoint-reference) | [Reading and updating students](#reading-and-updating-students) | [H2 and testing](#h2-and-testing) |
| | [Soft delete and hard delete](#soft-delete-and-hard-delete) | [Revision questions](#revision-questions) |

## Project layers

Postman acts as the client in these notes. It sends an HTTP request, and the Spring Boot application returns a status code and, where appropriate, a response body.

| File or layer | What it does |
| --- | --- |
| [pom.xml](./pom.xml) | Configures the Maven build. The Web MVC starter handles HTTP, Data JPA provides database access, the Validation starter checks input, and MySQL Connector/J connects the application to MySQL. The JPA and MVC test starters have test scope. |
| [CrudSpringDemoApplication.java](./src/main/java/com/jecrc/CRUDSpringDemo/CrudSpringDemoApplication.java) | The entry point. `main()` calls `SpringApplication.run(...)` and then prints `Hello World`. `@SpringBootApplication` enables auto-configuration and component scanning. |
| [StudentController.java](./src/main/java/com/jecrc/CRUDSpringDemo/controller/StudentController.java) | Defines six HTTP routes under `/api/students`. `@RestController` marks the class as a web controller. Each method uses `ResponseEntity<T>` to choose the HTTP status and response body. |
| [StudentService.java](./src/main/java/com/jecrc/CRUDSpringDemo/service/StudentService.java) | Applies the rules for each operation. This `@Service` class maps DTOs, looks up active students, sets timestamps and handles both kinds of deletion. |
| [StudentRepository.java](./src/main/java/com/jecrc/CRUDSpringDemo/repository/StudentRepository.java) | Extends `JpaRepository<Student, Long>`. `Student` is the entity type, and `Long` is the wrapper type for its primary key. Spring Data supplies the repository implementation. |
| [Student.java](./src/main/java/com/jecrc/CRUDSpringDemo/entity/Student.java) | The `@Entity` class represents a student row. Hibernate uses the mapping to read and write the row in MySQL. |

**Constructor injection.** The controller receives a `StudentService` through its constructor. The service receives a `StudentRepository` the same way. Spring supplies these objects at startup. To find out why a request returned `404`, start with the controller. To find out which fields an update changes, open the service.

## The entity and the four DTOs

A **Data Transfer Object (DTO)** describes the data crossing the API boundary. A request DTO holds input from the client, and a response DTO holds the data sent back. The `Student` entity represents the stored record. For example, `deleted` belongs to the entity, while the service adds `message` when it builds a response DTO.

| Java class | Fields and purpose |
| --- | --- |
| `Student` | Stores `id`, `name`, `age`, `email`, `rollNo`, `subject`, `deleted`, `createdAt` and `updatedAt`. `@Id` marks the primary key. `@GeneratedValue(strategy = GenerationType.IDENTITY)` lets the database generate it on insertion. |
| [CreateStudentRequestDto](./src/main/java/com/jecrc/CRUDSpringDemo/dto/CreateStudentRequestDto.java) | The service copies five fields from the request: `name`, `age`, `email`, `rollNo` and `subject`. This DTO also declares `createdAt` and `updatedAt`, but the service supplies its own timestamps. |
| [CreateStudentResponseDto](./src/main/java/com/jecrc/CRUDSpringDemo/dto/CreateStudentResponseDto.java) | Declares the generated `id`, the five student details, `message` and two timestamps. The application reuses this DTO for each item returned by `getAll`. |
| [UpdateStudentRequestDto](./src/main/java/com/jecrc/CRUDSpringDemo/dto/UpdateStudentRequestDto.java) | Contains `name`, `age`, `rollNo` and `subject`. The URL supplies the student ID. The service preserves the stored email address. |
| [UpdateStudentResponseDto](./src/main/java/com/jecrc/CRUDSpringDemo/dto/UpdateStudentResponseDto.java) | Declares `id`, `name`, `age`, `email`, `rollNo`, `subject`, `message` and both timestamps. The update operation uses its own mapper and message. |

The classes have private fields with public getters and setters. During mapping, the service reads a value through a getter on the source object and writes it through a setter on the destination object. Keep `id` and `rollNo` separate. Asha can have database ID `41` and class roll number `7`. The URL uses `41` to find her row.

## Endpoint reference

Append each path below to **`http://localhost:8081/api/students`**. Replace `{id}` or the example value `41` with the ID returned by your own create request.

| Operation | Method and path | Response |
| --- | --- | --- |
| Create a student | `POST /create` | **201 Created** with a `CreateStudentResponseDto` after validation and a successful save. See [Request validation](#request-validation) for the current `rollNo` issue. |
| Read one student | `GET /get/{id}` | **200** with the full `Student` entity, including a soft-deleted row. A missing ID returns **404** with an empty body. |
| List active students | `GET /getAll` | **200** with an array of `CreateStudentResponseDto` objects. If there are no active students, the body is `[]`. The capital **A** is part of the route. |
| Update a student | `PUT /update?id=41` | **200** with an `UpdateStudentResponseDto` for an active student. A missing or soft-deleted ID returns **404**. |
| Hard delete | `DELETE /delete/{id}` | Removes an existing row and returns **200** with the text `Student soft deleted successfully`. The message is misleading. A missing ID returns **404**. |
| Soft delete | `PATCH /delete-soft?id=41` | Sets `deleted=true` on an active row and returns **200** with the text `Record deleted`. A missing or already soft-deleted ID returns **404**. |

**Where does the input come from?** In `GET /get/41`, `@PathVariable` reads `41` from the path. In `PUT /update?id=41`, `@RequestParam` reads the `id` query parameter. `@RequestBody` reads the JSON body into a Java object. An older `PUT /update/{id}` mapping is commented out in the source. Use `/update?id=41` in Postman.

## Creating a student

![Create DTO mapping. The service copies five request fields into a Student entity, sets the timestamps, and maps the saved entity into a response with an ID and a message.](./dto-diagrams/02-create-dto-mapping.png)

1. Spring reads the JSON into a `CreateStudentRequestDto`. The controller uses `@Valid` to check the DTO before it calls `createStudent(...)`.
2. `mapToEntity(...)` creates a `Student`, copies the five student details and sets `deleted=false`. The new student can now appear in the active list once saved.
3. The service sets `createdAt` and `updatedAt` with two separate calls to `LocalDateTime.now()`, using the server’s local date and time.
4. `studentRepository.save(student)` persists the entity. The database generates the ID, which is now available on the saved entity.
5. `mapToDto(...)` copies the ID and student details into the response and sets `message` to `Student Saved Successfully`. The controller returns **201 Created**.

**Why can the response timestamps be `null`?** The service saves both timestamps on the entity. In both `mapToDto(...)` and `mapToUpdateDto(...)`, the lines that copy them into the response DTO are commented out. The DTO fields therefore remain unset. A single-student GET returns the entity itself, so it can show the stored timestamps.

## Request validation

`@Valid` on the create handler tells Spring to check the Jakarta Validation constraints on the request DTO. The field type matters as much as the value you send.

| Field | Declaration in this project | Effect |
| --- | --- | --- |
| `name` | `@NotBlank` and `@Size(min=2, max=50)` | Requires a name between 2 and 50 characters long, with at least one non-whitespace character. |
| `age` | `Integer` with JSpecify `@NonNull` and Jakarta `@Min(18)` | A supplied age must be at least 18. JSpecify describes nullness for analysis tools. `@Min` accepts `null`, so a missing age can reach the primitive `int` getter and fail during unboxing. |
| `email` | `@Email` | Checks the format of a supplied address. A separate presence constraint is needed to make email mandatory. |
| `rollNo` | Primitive `int` with `@NotEmpty` | `@NotEmpty` supports text, collections, maps and arrays. Applying it to an integer can raise `UnexpectedTypeException` before the request reaches the service, even when you send a positive roll number. |
| `subject` | `@NotBlank` | Requires at least one non-whitespace character. |

**For local practice.** If roll numbers must be positive, replace `@NotEmpty` on `int rollNo` with `@Positive`. An omitted primitive roll number defaults to `0` and will fail that check. If age is required, use Jakarta `@NotNull` with `@Min(18)` on `Integer age`, and use `Integer` in its getter and setter as well. These are suggested corrections. The current update handler has no `@Valid`, and its request DTO declares none of these constraints. [Jakarta `@NotEmpty` supported types](https://jakarta.ee/specifications/bean-validation/3.1/apidocs/jakarta/validation/constraints/notempty) · [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)

## Reading and updating students

**Read one student.** `findById(id)` returns an `Optional<Student>`. If it contains a student, the service returns that entity. If it is empty, the service returns `null` and the controller responds with **404**. This lookup checks only the ID, so a soft-deleted student can still be found.

**Read the active list.** `findByDeletedIsFalse()` is a *derived query method*. Spring Data reads the method name and selects rows where `deleted` is `false`. The service then converts the selected entities into DTOs.

```java
return studentList.stream()
        .map(this::mapToDto)
        .toList();
```

`stream()` starts with the active students. `map(this::mapToDto)` calls the same mapper used for the create response once for each student. `toList()` collects the results. This explains why each item can contain the message `Student Saved Successfully` even during a read. [Spring Data query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)

**Update one student.** `findByIdAndDeletedIsFalse(id)` requires both a matching ID and an active row. The service copies `name`, `rollNo`, `subject` and `age`, sets `deleted=false`, refreshes `updatedAt` and saves the entity. The stored `id`, `email` and `createdAt` are preserved. The update mapper returns the exact message `Student updated Successfully`.

Send all four editable fields even if only the subject has changed. The method calls all four setters. Omitting `name` can replace the stored name with `null`, and omitting `age` or `rollNo` can replace the stored value with `0`.

## Soft delete and hard delete

![Deletion flow. A soft delete keeps the row visible to a single-student GET. A hard delete removes the row, so the same GET returns 404.](./dto-diagrams/03-delete-and-visibility.png)

Suppose the ID is `41`. Read each row of the table as a separate starting state. The outcomes show what happens when each request starts in that state.

| Starting state | `GET /get/41` | `GET /getAll` | `PUT /update?id=41` | `PATCH /delete-soft?id=41` | `DELETE /delete/41` |
| --- | --- | --- | --- | --- | --- |
| Active | 200, `deleted=false` | Included | 200 | 200, sets flag to `true` | 200, removes row |
| Soft deleted | 200, `deleted=true` | Excluded | 404 | 404 | 200, removes row |
| Row missing | 404 | Excluded | 404 | 404 | 404 |

`deleteStudentSoftly(...)` loads an active student, calls `setDeleted(true)` and saves the entity. This method leaves `updatedAt` at its previous value. `deleteStudent(...)` calls `existsById(id)` followed by `deleteById(id)`, so it can also remove a previously soft-deleted row. To verify which action occurred, call `GET /get/41` afterward. A soft delete returns a student with `deleted=true` on that follow-up GET. A hard delete produces **404**.

## Run the project

1. Install JDK **25** and Maven, and start a local MySQL server. Run `mvn -version` to check which JDK Maven is using. Open the `CRUDSpringDto` directory containing `pom.xml`.
2. Create the practice database in MySQL using the SQL below. The project expects MySQL on port **3307**. If your server uses **3306**, set `SPRING_DATASOURCE_URL` to `jdbc:mysql://localhost:3306/student_crud_db` for your local run.
3. Set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in your IDE’s run configuration or terminal environment. This lets you use your local account without committing your password.
4. Run `CrudSpringDemoApplication.main()` in your IDE or run `mvn spring-boot:run` from the project directory. The application accepts HTTP requests on port **8081**.

```sql
CREATE DATABASE IF NOT EXISTS student_crud_db;
```

| Runtime setting | Purpose |
| --- | --- |
| `spring.datasource.url=jdbc:mysql://localhost:3307/student_crud_db` | Selects the MySQL server and database. |
| `server.port=8081` | Sets the port used in the Postman base URL. |
| `spring.jpa.hibernate.ddl-auto=update` | Allows Hibernate to create or adjust mapped tables after connecting to the database. |
| `spring.jpa.show-sql=true` and `spring.jpa.properties.hibernate.format_sql=true` | Display and format generated SQL in the console. |

[Runtime configuration](./src/main/resources/application.properties)

## Postman walkthrough

Set a Postman variable named `baseUrl` to `http://localhost:8081/api/students`. For POST and PUT, choose **Body → raw → JSON** and check that `Content-Type` is `application/json`. The successful create example assumes you have applied the local `rollNo` correction in [Request validation](#request-validation).

**1. Create Asha’s record.** Send `POST {{baseUrl}}/create` with this body. Copy the generated `id` from the response. Use that ID wherever the following examples show `41`.

```json
{
  "name": "Asha Jain",
  "age": 20,
  "email": "asha@example.com",
  "rollNo": 7,
  "subject": "Physics"
}
```

**2. Compare the two read responses.** Send `GET {{baseUrl}}/get/41` and find the `deleted` field on the entity. Then send `GET {{baseUrl}}/getAll` and find the `message` field on Asha’s item in the array. The same student appears in two different response shapes.

**3. Change her subject.** Send `PUT {{baseUrl}}/update?id=41` with the body below. Expect **200**, the new subject `Chemistry`, and the same email address supplied at creation.

```json
{
  "name": "Asha Jain",
  "age": 20,
  "rollNo": 7,
  "subject": "Chemistry"
}
```

**4. Compare the two delete operations.** Run these requests in order on the practice record you just created.

| Step | Request | What to look for |
| --- | --- | --- |
| 1 | `PATCH {{baseUrl}}/delete-soft?id=41` | **200** and the text `Record deleted`. |
| 2 | `GET {{baseUrl}}/get/41` | **200** and a student whose `deleted` field is `true`. |
| 3 | `GET {{baseUrl}}/getAll` | Student 41 is absent. If she was the only active student, the response is **200** with `[]`. |
| 4 | `DELETE {{baseUrl}}/delete/41` | **200** and the text `Student soft deleted successfully`. The service has now removed the row. |
| 5 | `GET {{baseUrl}}/get/41` | **404** because the row no longer exists. |

## H2 and testing

[CrudSpringDemoApplicationTests](./src/test/java/com/jecrc/CRUDSpringDemo/CrudSpringDemoApplicationTests.java) contains one JUnit `@Test` method, `contextLoads()`. `@SpringBootTest` starts the Spring application context. The method body is empty, so a pass tells you the application started with the test configuration. Checking POST validation, DTO fields and deletion behaviour requires separate tests or the Postman requests above.

| Configuration | Database and behaviour |
| --- | --- |
| Normal application | MySQL on port `3307` with `ddl-auto=update`. |
| [Test configuration](./src/test/resources/application.properties) | Uses the in-memory H2 database `jdbc:h2:mem:student_crud_test;DB_CLOSE_DELAY=-1`. This setting keeps the database alive in the same JVM after the last connection closes. `ddl-auto=create-drop` creates the schema at startup and drops it when the context closes. |

Run `mvn test` from the project directory. The committed Surefire report records **1 test, 0 failures and 0 errors**, and H2 was available in that run. The current `pom.xml` has no direct H2 dependency. If a fresh run reports a missing H2 driver, add `com.h2database:h2` with **test** scope. The `target/` directory contains outputs from a previous build. The implementation is under `src/`.

## Revision questions

| Question | Answer |
| --- | --- |
| Why does the create request omit the ID? | `GenerationType.IDENTITY` lets the database generate the primary key. |
| Why does updating the subject preserve the email? | The update DTO has no email field, and the service only copies the four editable fields. |
| What does `getAll` return when there are no active students? | **200** and an empty JSON array, because the controller returns `ok(students)`. |
| Why does a single GET still return **200** after a soft delete? | The single lookup uses `findById`, which can find the stored row regardless of its `deleted` flag. |
| Why can create fail even with a valid roll number? | The DTO applies `@NotEmpty` to an `int`, a type the constraint does not support. |

These examples follow the implementation in [Training_Modules / CRUDSpringDto at commit `0e577fd`](https://github.com/Payanshi2006/Training_Modules/tree/0e577fd286bf031eebd45c0ca6ae5e3d28489644/CRUDSpringDto).
