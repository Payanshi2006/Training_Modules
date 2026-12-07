# Student CRUD API with Spring Boot and MySQL

Study notes for `Training_Modules/CRUDSpringDemo_Today/Today_CRUDSpringDemo`. This project lets a client create a student record, read one or all students, update a student, and delete a record. Those four actions give **CRUD** its name: **C**reate, **R**ead, **U**pdate and **D**elete.

Imagine correcting a student's subject from **Physics** to **Chemistry**. Which ID selects the student? Which Java class changes the subject? What does Postman show if that ID is missing? Follow student **101** through the examples to answer all three.

| Start here | Then trace the code | Try it |
| --- | --- | --- |
| [Project map](#project-map) | [Create a student](#create-a-student) | [Run the project](#run-the-project) |
| [Student fields](#student-fields) | [Read one or all students](#read-one-or-all-students) | [Postman walkthrough](#postman-walkthrough) |
| [Spring annotations](#spring-annotations) | [Update a student](#update-a-student) | [Check your understanding](#check-your-understanding) |
| [Endpoint reference](#endpoint-reference) | [Delete a student](#delete-a-student) | [What the test checks](#what-the-test-checks) |

## Project map

| File | What it does in this project |
| --- | --- |
| [pom.xml](./pom.xml) | Maven build configuration. It sets Java **25** and Spring Boot **4.1.2**. The Web MVC starter handles HTTP, the Data JPA starter provides persistence support, and MySQL Connector/J is the runtime database driver. |
| [CrudSpringDemoApplication.java](./src/main/java/com/jecrc/CRUDSpringDemo/CrudSpringDemoApplication.java) | Application entry point. Its `main` method starts Spring with `SpringApplication.run(...)`, then prints `Hello World` to the console. |
| [StudentController.java](./src/main/java/com/jecrc/CRUDSpringDemo/controller/StudentController.java) | Defines five HTTP endpoints. Reads input from the request, calls the service, and chooses the HTTP status and body. |
| [StudentService.java](./src/main/java/com/jecrc/CRUDSpringDemo/service/StudentService.java) | Implements the decisions behind each operation, such as which fields to copy on update and what to return when an ID is missing. |
| [StudentRepository.java](./src/main/java/com/jecrc/CRUDSpringDemo/repository/StudentRepository.java) | Extends `JpaRepository<Student, Long>`. Spring Data supplies the implementation of methods such as `findById` and `save`. |
| [Student.java](./src/main/java/com/jecrc/CRUDSpringDemo/entity/Student.java) | Represents one student. The class is used both as a database entity and as the object sent or received by the API. |
| [application.properties](./src/main/resources/application.properties) | Selects the MySQL database, enables SQL logging and configures Hibernate to update the table structure. |

**Dependency injection.** Look at the two constructors. The controller asks for a `StudentService`, and the service asks for a `StudentRepository`. When Spring starts, it supplies those objects. Each class can then call its dependency through a field. The application class sits in `com.jecrc.CRUDSpringDemo`, above the project's controller, service, entity and repository packages.

**How persistence fits in.** The repository exposes Java methods. JPA defines how Java objects map to stored data. Hibernate implements JPA here, and the MySQL driver carries database operations to MySQL. The service can therefore call `findById(101L)` without writing a SQL query itself.

## Student fields

An **entity** is a Java class that JPA can store. One `Student` object represents one row, and `@Id` identifies its primary key. The class has a no-argument constructor plus getters and setters. The same field names are used as JSON properties in Postman.

| JSON property | Java type | How the code uses it |
| --- | --- | --- |
| `id` | `long` | Primary key. The entity has no `@GeneratedValue`. Supply a fresh ID when practising create. |
| `name` | `String` | Student's name. Copied on update. |
| `email` | `String` | Email address. Copied on update. |
| `age` | `int` | Age in years. Copied on update. |
| `rollNo` | `int` | Roll number. The endpoints look up a student by `id`, even if the roll number happens to match it. |
| `subject` | `String` | Subject being studied. Copied on update. |
| `deleted` | `Boolean` | Can be `true`, `false` or `null`. The read methods do not filter on this field, and the delete method removes the row. |

**Why does the repository use `Long`?** Its type arguments are the entity type and the ID type. Java generics take reference types, so `Long` is the wrapper used for the entity's primitive `long` key.

## Spring annotations

| Annotation or type | Where to look | Meaning in this code |
| --- | --- | --- |
| `@SpringBootApplication` | Application class | Enables Boot configuration, auto-configuration and component scanning. |
| `@RestController` | `StudentController` | Exposes handler methods. Returned student objects can be written into the HTTP response as JSON. |
| `@RequestMapping("/api/students")` | Controller class | Supplies the prefix shared by all five routes. |
| `@PostMapping`, `@GetMapping`, `@PutMapping`, `@DeleteMapping` | Controller methods | Combine an HTTP verb with a route suffix. The same URL with a different verb is a different request. |
| `@RequestBody` | Create and update parameters | Spring reads the JSON request body into a `Student` object. |
| `@PathVariable` | ID parameters | For a path ending in `/101`, Spring passes the number `101` to the method's `Long id` parameter. |
| `@Service` | `StudentService` | Registers the class with Spring so the controller can receive it through its constructor. |
| `@Entity`, `@Id` | `Student` and its `id` field | Mark the class as persistent and identify the field used to locate a row. |
| `ResponseEntity<T>` | Controller return types | Combines an HTTP status with an optional body. Here `T` is a student, a list of students, or a message string. |

The `@Repository` line in `StudentRepository` is commented out. Spring Data still discovers the interface because it extends `JpaRepository` and sits in the scanned repository package. [Spring MVC request bodies](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestbody.html)

## Endpoint reference

The routes below reproduce the controller mappings, including the capital **A** in `getAll`. Replace `{id}` with an actual ID.

| Operation | Method and path | Input | Successful response | Missing data |
| --- | --- | --- | --- | --- |
| Create | `POST /api/students/create` | Student JSON with a fresh ID | **201 Created**, student JSON | The code defines no duplicate-ID rejection. |
| Read one | `GET /api/students/get/{id}` | ID in path | **200 OK**, one student | **404**, empty body |
| Read all | `GET /api/students/getAll` | No body | **200 OK**, JSON array when nonempty | **404**, empty body when the list is empty |
| Update | `PUT /api/students/update/{id}` | ID in path and JSON with all five editable fields | **200 OK**, saved student | **404**, empty body |
| Delete | `DELETE /api/students/delete/{id}` | ID in path | **200 OK**, text `Record deleted` | **404**, empty body |

*Hinglish cue.* URL ka ID batata hai **kaunsa student** chahiye. Request body batati hai **us student ki details** kya hain.

## Create a student

Send a JSON object to `POST /api/students/create`. Spring MVC converts it into a `Student` and passes it to the controller. Read the sequence from top to bottom. Solid arrows show calls. Dotted arrows show what comes back.

```mermaid
sequenceDiagram
    participant P as Postman
    participant C as StudentController
    participant S as StudentService
    participant R as StudentRepository
    participant D as MySQL
    P->>C: POST student JSON
    C->>S: createStudent(student)
    S->>R: save(student)
    R->>D: Persist via Hibernate and JDBC
    D-->>R: Database result
    R-->>S: Saved entity
    S-->>C: Original student argument
    C-->>P: 201 Created and student JSON
```

Two details matter when you trace the return path. First, `createStudent` stores the result of `save(studentReq)` in `studentResp` but returns `studentReq`. With a manually supplied ID and ordinary fields, the two objects can look identical in JSON. Second, create calls `save` without checking whether the ID already exists. Reusing an ID can change an existing row. To observe an actual insertion, use an unused ID. [Spring Data JPA entity persistence](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html)

## Read one or all students

The two GET methods return different shapes. Reading one student asks a yes/no question about a specific ID. Reading all asks whether the resulting list contains any students.

```mermaid
flowchart TD
    A{"Which GET route?"}
    A -->|"get by ID"| B["findById returns an Optional"]
    A -->|"getAll"| C["findAll returns a List"]
    B --> D{"Student present?"}
    C --> E{"List empty?"}
    D -->|Yes| F["200 and one student"]
    D -->|No| G["404 and empty body"]
    E -->|Yes| G
    E -->|No| H["200 and a JSON array"]
```

An `Optional<Student>` can hold one student or be empty. For a missing ID, `StudentService.getStudent` returns `null`, which the controller turns into **404**. For `getAll`, the service returns the list directly. The controller checks `isEmpty()` and explicitly chooses **404** for an empty database. With one saved student, `getAll` returns an array containing one object.

## Update a student

Suppose student `101` currently studies Physics. Send `PUT /api/students/update/101` with all five editable fields and `"subject": "Chemistry"`. The service first looks up the record using the path ID.

```mermaid
flowchart TD
    A["PUT update for student 101"] --> B["Look up the path ID"]
    B --> C{"Student found?"}
    C -->|No| D["Service returns null"]
    D --> E["Controller returns 404"]
    C -->|Yes| F["Copy the five editable fields"]
    F --> G["Save the existing student"]
    G --> H["Return 200 and updated student"]
```

The service calls setters for **name, rollNo, subject, email and age**. It leaves the stored `id` and `deleted` value unchanged. Even if the body contains a different ID, the path ID selects the row. See the actual setter calls in [StudentService.java](./src/main/java/com/jecrc/CRUDSpringDemo/service/StudentService.java).

**Why send all five fields?** This method copies every one of them from a newly deserialized object. If you send only `subject`, omitted strings such as `name` can become `null`, and omitted primitive integers such as `age` can become `0`. For a one-field correction, keep the other four values in the body.

## Delete a student

`DELETE /api/students/delete/101` first calls `existsById(101)`. If the ID exists, the service calls `deleteById(101)` and returns `true`. The controller sends **200 OK** with the text `Record deleted`. A second request for the same ID takes the other branch.

```mermaid
flowchart TD
    A["DELETE student 101"] --> B{"Does ID 101 exist?"}
    B -->|Yes| C["deleteById removes the row"]
    C --> D["200 with Record deleted"]
    B -->|No| E["404 with empty body"]
```

This is a **hard delete**. A **soft delete** would keep a row and mark it as deleted. The entity has a `deleted` field and the controller ends with a comment about soft deletion, but the implemented delete method physically removes the row. Calling GET for the same ID after a successful delete therefore gives **404**.

## Run the project

1. Start a local MySQL server. For a fresh setup, execute the SQL below in MySQL Workbench or a MySQL client using an account with permission to create a database.
2. Open the inner `Today_CRUDSpringDemo` folder that contains `pom.xml`. Configure your local MySQL username and password in your IDE's run configuration using `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. This keeps your own password out of the notes and Git history.
3. Use JDK **25**. In IntelliJ, select that project SDK, import the Maven project and run `CrudSpringDemoApplication.main`. With Maven installed, you can instead run `mvn spring-boot:run` from the same folder. Use `mvn -version` to check which JDK Maven is using.
4. After startup completes, open Postman. With the default server port, the base URL is `http://localhost:8080/api/students`.

```sql
CREATE DATABASE IF NOT EXISTS student_crud_db;
```

| Setting in this module | What it means while practising |
| --- | --- |
| `jdbc:mysql://localhost:3306/student_crud_db` | The application connects to the MySQL server on port 3306 and selects this database. The JDBC URL points to MySQL, even though the project folder also contains a `.db` file. |
| `spring.jpa.hibernate.ddl-auto=update` | Once connected, Hibernate can create or adjust mapped tables. The database named in the URL must already be accessible. |
| `spring.jpa.show-sql=true` | Look at the application console to see SQL generated during a request. |
| `spring.jpa.properties.hibernate.format_sql=true` | Hibernate formats the logged SQL so it is easier to read. |

## Postman walkthrough

Use a **practice database** and an unused ID. These examples use `101`. Set a Postman variable named `baseUrl` to `http://localhost:8080/api/students`, or replace `{{baseUrl}}` below with that address.

### 1. Create the record

Choose **POST** and enter `{{baseUrl}}/create`. Open **Body → raw → JSON** and paste the body below. In **Headers**, check that `Content-Type` is `application/json`. Send the request and look for **201 Created**.

```json
{
  "id": 101,
  "name": "Asha",
  "email": "asha@example.com",
  "age": 19,
  "rollNo": 7,
  "subject": "Physics",
  "deleted": false
}
```

### 2. Read it back

Send **GET** to `{{baseUrl}}/get/101` with no request body. Expect **200** and one student object. Next, send **GET** to `{{baseUrl}}/getAll`. Find ID `101` inside the returned JSON array. In this example, `/get/7` would look for a student with ID 7, regardless of who has roll number 7.

### 3. Correct the subject

Choose **PUT** and enter `{{baseUrl}}/update/101`. Use **Body → raw → JSON** again. The path supplies the ID. Send all five editable fields.

```json
{
  "name": "Asha",
  "email": "asha@example.com",
  "age": 19,
  "rollNo": 7,
  "subject": "Chemistry"
}
```

Expect **200**. The response should show `id: 101`, `subject: Chemistry` and `deleted: false`. Send **GET** to `{{baseUrl}}/get/101` again to confirm that the changed subject was stored.

### 4. Delete and verify

| Send these requests in order | What to expect |
| --- | --- |
| `DELETE {{baseUrl}}/delete/101` | **200** with the text `Record deleted` |
| `GET {{baseUrl}}/get/101` | **404** with an empty body |
| `DELETE {{baseUrl}}/delete/101` again | **404** because the record is already gone |
| `GET {{baseUrl}}/getAll` | **404** if 101 was the last row, otherwise **200** with the remaining students |

## What the test checks

The project's `contextLoads()` method is marked `@Test`, and the class uses `@SpringBootTest`. The test asks Spring Boot to start its application context. A startup failure makes the test fail. The method contains no HTTP calls or assertions about student records. Use the Postman walkthrough to exercise the specific endpoint behaviours above. [CrudSpringDemoApplicationTests.java](./src/test/java/com/jecrc/CRUDSpringDemo/CrudSpringDemoApplicationTests.java)

## Check your understanding

| Question | Answer |
| --- | --- |
| Who chooses between 200 and 404? | The controller. It receives a student, a list, `null`, or a deletion result from the service. |
| Which call finds one student, and what does it return? | `findById(id)` returns `Optional<Student>`. An empty optional means no matching row. |
| What happens if the last student is deleted and you call `getAll`? | The repository returns an empty list. This controller sends 404. |
| Can PUT change the primary key or the `deleted` flag? | The current update method copies five other fields and leaves these two as stored. |
| Why can the first DELETE return 200 and the second return 404? | The first removes the row. The second existence check finds no matching ID. |

[View the original training module on GitHub](https://github.com/Payanshi2006/Training_Modules/tree/main/CRUDSpringDemo_Today/Today_CRUDSpringDemo)
