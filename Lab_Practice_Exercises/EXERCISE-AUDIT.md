# Lab exercise checklist

Audit against the supplied Wipro TalentNext day-wise hands-on exercise document (excluding the separately assigned capstone). There are 147 numbered exercise prompts in 32 lab topics. Each section below identifies the original prompts and the corresponding submission folder. The prompts are mapped to the day’s shared source, guide and evidence; not every individual bullet or command has its own screenshot.

The screenshots are actual captured browser pages or readable displays of actual execution transcripts. Postman collection tests use Newman CLI, not the Postman desktop GUI. The initial frontend runtime tests used the H2 demo backend; [follow-up GitHub Actions verification](https://github.com/SriVenkatG/WTN-FullStack-Practice/actions/runs/52246265337) confirmed both actual frontends against a real MySQL-backed Spring Boot API. The code was prepared with AI assistance and should be reviewed and understood before submission. The separately assigned capstone is now available in [Capstone_Project](../Capstone_Project/README.md), with its own execution evidence. It is not counted among the 147 lab prompts.

For measured execution results and reproduction refer to [VALIDATION.md](VALIDATION.md).

## Exercise index

### Day 01 — Spring REST API Fundamentals (2 exercises)

[Source and run guide](Day-01-Spring-REST/README.md) · [Actual execution evidence](Day-01-Spring-REST/screenshots/)

- Exercise 1: Create a Spring Boot Student Management application.
- Exercise 2: Test all endpoints using Postman.

### Day 02 — Spring Data JPA and Database Connectivity (3 exercises)

[Source and run guide](Day-02-Spring-Data-JPA/README.md) · [Actual execution evidence](Day-02-Spring-Data-JPA/screenshots/)

- Exercise 1: Connect Spring Boot with MySQL.
- Exercise 2: Add custom repository methods:
- Exercise 3: Verify the records in MySQL.

### Day 03 — Spring Data JPA Advanced Operations (3 exercises)

[Source and run guide](Day-03-JPA-Advanced/README.md) · [Actual execution evidence](Day-03-JPA-Advanced/screenshots/)

- Exercise 1: Implement pagination and sorting.
- Exercise 2: Implement entity relationships:
- Exercise 3: Implement custom JPQL queries.

### Day 04 — Exception Handling and REST API Validation (3 exercises)

[Source and run guide](Day-04-Exception-Handling/README.md) · [Actual execution evidence](Day-04-Exception-Handling/screenshots/)

- Exercise 1: Create custom exceptions:
- Exercise 2: Implement global exception handling using @ControllerAdvice and @ExceptionHandler.
- Exercise 3: Add validation:

### Day 05 — Spring Testing and Mocking (4 exercises)

[Source and run guide](Day-05-Spring-Testing/README.md) · [Actual execution evidence](Day-05-Spring-Testing/screenshots/)

- Exercise 1: Write JUnit test cases for StudentService.
- Exercise 2: Test the following:
- Exercise 3: Use Mockito:
- Exercise 4: Write integration tests for REST endpoints using MockMvc.

### Day 06 — API Documentation using OpenAPI (4 exercises)

[Source and run guide](Day-06-OpenAPI/README.md) · [Actual execution evidence](Day-06-OpenAPI/screenshots/)

- Exercise 1: Integrate Springdoc OpenAPI into the Student Management application.
- Exercise 2: Document:
- Exercise 3: Add API descriptions, request parameters, response codes and schemas.
- Exercise 4: Open Swagger UI and execute the APIs.

### Day 07 — Introduction to Microservices (4 exercises)

[Source and run guide](Day-07-Monolithic-Architecture/README.md) · [Actual execution evidence](Day-07-Monolithic-Architecture/screenshots/)

- Exercise 1: Develop a monolithic Student Management application containing:
- Exercise 2: Identify dependencies between modules.
- Exercise 3: Draw the architecture of a monolithic application.
- Exercise 4: Explain the difference between monolithic and microservices architectures.

### Day 08 — Convert Monolith into Microservices (4 exercises)

[Source and run guide](Day-08-Microservices/README.md) · [Actual execution evidence](Day-08-Microservices/screenshots/)

- Exercise 1: Create independent Spring Boot projects.
- Exercise 2: Create separate REST controllers and service classes.
- Exercise 3: Configure separate databases or schemas.
- Exercise 4: Test each service independently using Postman.

### Day 09 — Netflix OSS and Spring Cloud (6 exercises)

[Source and run guide](Day-09-Netflix-Eureka/README.md) · [Actual execution evidence](Day-09-Netflix-Eureka/screenshots/)

- Exercise 1: Create a Eureka Discovery Server.
- Exercise 2: Register Student Service with Eureka.
- Exercise 3: Register Course Service with Eureka.
- Exercise 4: Register Marks Service with Eureka.
- Exercise 5: Verify all registered services through the Eureka dashboard.
- Exercise 6: Implement service-to-service communication using Spring Cloud LoadBalancer and OpenFeign.

### Day 10 — Spring Cloud Gateway (5 exercises)

[Source and run guide](Day-10-Spring-Cloud-Gateway/README.md) · [Actual execution evidence](Day-10-Spring-Cloud-Gateway/screenshots/)

- Exercise 1: Create an API Gateway application.
- Exercise 2: Configure routing:
- Exercise 3: Send all requests through the Gateway.
- Exercise 4: Test service discovery-based routing.
- Exercise 5: Compare direct service access with Gateway access.

### Day 11 — Circuit Breaker using Resilience4J (5 exercises)

[Source and run guide](Day-11-Resilience4J/README.md) · [Actual execution evidence](Day-11-Resilience4J/screenshots/)

- Exercise 1: Integrate Resilience4J into Student Service.
- Exercise 2: Configure:
- Exercise 3: Simulate Course Service failure.
- Exercise 4: Verify fallback response.
- Exercise 5: Observe circuit breaker states:

### Day 12 — Event-Driven Microservices using Apache Kafka (7 exercises)

[Source and run guide](Day-12-Apache-Kafka/README.md) · [Actual execution evidence](Day-12-Apache-Kafka/screenshots/)

- Exercise 1: Set up Kafka and start the broker.
- Exercise 2: Create a Kafka topic named student-events.
- Exercise 3: Create a Kafka Producer.
- Exercise 4: Send a student registration event.
- Exercise 5: Create a Kafka Consumer.
- Exercise 6: Receive and display the student registration event.
- Exercise 7: Integrate Kafka with Student Service and Marks Service.

### Day 13 — GenAI and Backend Evaluation (5 exercises)

[Source and run guide](Day-13-GenAI-Backend-Evaluation/README.md) · [Actual execution evidence](Day-13-GenAI-Backend-Evaluation/screenshots/)

- Exercise 1: Use GenAI to generate sample REST API test cases.
- Exercise 2: Use GenAI to explain a Spring Boot exception and suggest debugging steps.
- Exercise 3: Generate sample SQL queries and verify their correctness.
- Exercise 4: Ask GenAI to review a Spring Boot service class and identify possible improvements.
- Exercise 5: Complete the backend mini-project.

### Day 14 — Introduction to React and Project Setup (4 exercises)

[Source and run guide](Day-14-React-Setup/README.md) · [Actual execution evidence](Day-14-React-Setup/screenshots/)

- Exercise 1: Install Node.js and npm.
- Exercise 2: Create a React application.
- Exercise 3: Understand:
- Exercise 4: Create a Welcome component displaying student information.

### Day 15 — React Components and JSX (4 exercises)

[Source and run guide](Day-15-React-Components/README.md) · [Actual execution evidence](Day-15-React-Components/screenshots/)

- Exercise 1: Create the following components:
- Exercise 2: Display components inside App.jsx.
- Exercise 3: Create reusable StudentCard components.
- Exercise 4: Display 5 student records using component composition.

### Day 16 — React Props and State (4 exercises)

[Source and run guide](Day-16-React-Props-State/README.md) · [Actual execution evidence](Day-16-React-Props-State/screenshots/)

- Exercise 1: Create a StudentCard component using props.
- Exercise 2: Create a counter application using useState.
- Exercise 3: Create a marks calculator.
- Exercise 4: Create a student search application using state.

### Day 17 — React Events, Refs and Lifecycle (4 exercises)

[Source and run guide](Day-17-React-Events-Lifecycle/README.md) · [Actual execution evidence](Day-17-React-Events-Lifecycle/screenshots/)

- Exercise 1: Create an application with:
- Exercise 2: Use useRef to:
- Exercise 3: Understand class component lifecycle methods:
- Exercise 4: Implement equivalent functionality using useEffect.

### Day 18 — Composable Components and Form Handling (5 exercises)

[Source and run guide](Day-18-React-Forms/README.md) · [Actual execution evidence](Day-18-React-Forms/screenshots/)

- Exercise 1: Create a reusable Student Registration Form.
- Exercise 2: Implement controlled components.
- Exercise 3: Implement uncontrolled components.
- Exercise 4: Add validation:
- Exercise 5: Display submitted student details.

### Day 19 — Higher Order Components and Render Props (4 exercises)

[Source and run guide](Day-19-React-HOC-Render-Props/README.md) · [Actual execution evidence](Day-19-React-HOC-Render-Props/screenshots/)

- Exercise 1: Create a Higher Order Component named withLogger.
- Exercise 2: Use it to wrap StudentList and CourseList.
- Exercise 3: Create a simple render props example.
- Exercise 4: Compare:

### Day 20 — Context API and React Router (5 exercises)

[Source and run guide](Day-20-React-Context-Router/README.md) · [Actual execution evidence](Day-20-React-Context-Router/screenshots/)

- Exercise 1: Create an application with:
- Exercise 2: Implement navigation using React Router.
- Exercise 3: Implement Context API.
- Exercise 4: Create a user authentication context.
- Exercise 5: Implement protected routes for the Student Dashboard.

### Day 21 — Routing Transitions and NodeJS (6 exercises)

[Source and run guide](Day-21-React-Routing-NodeJS/README.md) · [Actual execution evidence](Day-21-React-Routing-NodeJS/screenshots/)

- Exercise 1: Implement nested routing.
- Exercise 2: Implement dynamic routing using student ID.
- Exercise 3: Implement navigation between pages.
- Exercise 4: Create a basic Node.js server using the http module.
- Exercise 5: Understand:
- Exercise 6: Create a simple Node.js server that returns student information in JSON format.

### Day 22 — ReactJS Evaluation and Backend Integration (4 exercises)

[Source and run guide](Day-22-React-API-Integration/README.md) · [Actual execution evidence](Day-22-React-API-Integration/screenshots/)

- Exercise 1: Connect React frontend to Spring Boot REST APIs using fetch or Axios.
- Exercise 2: Implement:
- Exercise 3: Display loading and error messages.
- Exercise 4: Complete the React Student Management mini-project.

### Day 24 — TypeScript Fundamentals (6 exercises)

[Source and run guide](Day-24-TypeScript/README.md) · [Actual execution evidence](Day-24-TypeScript/screenshots/)

- Exercise 1: Install TypeScript.
- Exercise 2: Write programs using:
- Exercise 3: Create a Student class with:
- Exercise 4: Implement inheritance.
- Exercise 5: Implement interfaces.
- Exercise 6: Create an array of Student objects and display the details.

### Day 25 — Angular Overview and Angular CLI (4 exercises)

[Source and run guide](Day-25-Angular-CLI/README.md) · [Actual execution evidence](Day-25-Angular-CLI/screenshots/)

- Exercise 1: Install Node.js and Angular CLI.
- Exercise 2: Create an Angular application.
- Exercise 3: Understand:
- Exercise 4: Create the following components:

### Day 26 — Angular Components and Data Binding (6 exercises)

[Source and run guide](Day-26-Angular-Data-Binding/README.md) · [Actual execution evidence](Day-26-Angular-Data-Binding/screenshots/)

- Exercise 1: Create StudentComponent.
- Exercise 2: Implement interpolation.
- Exercise 3: Implement property binding.
- Exercise 4: Implement event binding.
- Exercise 5: Implement two-way binding using ngModel.
- Exercise 6: Create a Student Profile page.

### Day 27 — Angular Directives and Pipes (5 exercises)

[Source and run guide](Day-27-Angular-Directives-Pipes/README.md) · [Actual execution evidence](Day-27-Angular-Directives-Pipes/screenshots/)

- Exercise 1: Implement structural control flow:
- Exercise 2: Understand traditional structural directives:
- Exercise 3: Implement attribute directives:
- Exercise 4: Implement built-in pipes:
- Exercise 5: Create a Student List with department filtering.

### Day 28 — Nested Components and Component Communication (5 exercises)

[Source and run guide](Day-28-Angular-Component-Communication/README.md) · [Actual execution evidence](Day-28-Angular-Component-Communication/screenshots/)

- Exercise 1: Create:
- Exercise 2: Pass student information from parent to child using @Input.
- Exercise 3: Send selected student information from child to parent using @Output and EventEmitter.
- Exercise 4: Create a reusable StudentCard component.
- Exercise 5: Display multiple student cards using the parent component.

### Day 29 — Angular Lifecycle Methods (5 exercises)

[Source and run guide](Day-29-Angular-Lifecycle/README.md) · [Actual execution evidence](Day-29-Angular-Lifecycle/screenshots/)

- Exercise 1: Understand Angular lifecycle methods:
- Exercise 2: Implement ngOnInit() to load student records.
- Exercise 3: Implement ngOnChanges() to track changes in input properties.
- Exercise 4: Implement ngOnDestroy() for cleanup.
- Exercise 5: Observe lifecycle execution using console.log().

### Day 30 — Angular Services and Dependency Injection (5 exercises)

[Source and run guide](Day-30-Angular-Services-DI/README.md) · [Actual execution evidence](Day-30-Angular-Services-DI/screenshots/)

- Exercise 1: Create StudentService.
- Exercise 2: Move student data from StudentComponent to StudentService.
- Exercise 3: Inject StudentService into StudentComponent.
- Exercise 4: Implement methods:
- Exercise 5: Understand dependency injection.

### Day 31 — Angular Routing and REST API Integration (6 exercises)

[Source and run guide](Day-31-Angular-Routing-REST/README.md) · [Actual execution evidence](Day-31-Angular-Routing-REST/screenshots/)

- Exercise 1: Create routes:
- Exercise 2: Implement RouterLink and RouterOutlet.
- Exercise 3: Implement dynamic routing.
- Exercise 4: Use HttpClient to connect Angular with Spring Boot REST APIs.
- Exercise 5: Display student records from MySQL through the backend API.
- Exercise 6: Implement loading and error handling.

### Day 32 — Angular Forms (5 exercises)

[Source and run guide](Day-32-Angular-Forms/README.md) · [Actual execution evidence](Day-32-Angular-Forms/screenshots/)

- Exercise 1: Create Student Registration Form using Template-Driven Forms.
- Exercise 2: Implement Reactive Forms.
- Exercise 3: Add validations:
- Exercise 4: Display validation messages.
- Exercise 5: Submit form data to Spring Boot REST API.

### Day 33 — Angular Material and Angular Evaluation (5 exercises)

[Source and run guide](Day-33-Angular-Material/README.md) · [Actual execution evidence](Day-33-Angular-Material/screenshots/)

- Exercise 1: Install Angular Material.
- Exercise 2: Implement:
- Exercise 3: Develop Student Management Dashboard.
- Exercise 4: Integrate all CRUD REST APIs.
- Exercise 5: Complete the Angular mini-project.
