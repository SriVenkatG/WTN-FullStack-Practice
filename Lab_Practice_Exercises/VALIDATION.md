# Lab verification report

## Summary
- **147 numbered exercises across 32/32 described lab topics:** source and execution screenshot folder present. The document’s example skips Day 23; there was no separately identified topic to implement for that day.
- **70 execution screenshots**: 65 locally captured (including 10 additional audit screenshots) and 5 captured by successful GitHub Actions MySQL verification. Screenshots of error/validation states are intentionally labelled.
- **7 Spring Boot projects packaged successfully** (Day 01, Day 02, Student, Course, Marks, Eureka and Gateway); 8 JPA/service/MockMvc tests and 3 independent service unit tests passed.
- **React and Angular production builds, TypeScript execution, Node HTTP test** passed.
- **MySQL verification:** [GitHub Actions run 1](https://github.com/SriVenkatG/WTN-FullStack-Practice/actions/runs/52243889676) completed successfully; it wrote evidence to Day 02 and Day 13. [Run 2](https://github.com/SriVenkatG/WTN-FullStack-Practice/actions/runs/52244346994) also completed successfully: all three independent services stored and retrieved records from their own MySQL schema, and screenshot evidence was committed.
- **MySQL-to-frontend verification:** [GitHub Actions run 3](https://github.com/SriVenkatG/WTN-FullStack-Practice/actions/runs/52246265337) passed; both React and Angular displayed a real student record from MySQL via Spring Boot. Matching SQL, API response, and browser screenshots are committed.
- Kafka was tested using a local standalone broker; the supplied Compose configuration is for setup on a computer with Docker.
- Local Java builds used Java 21 with source/target 17 because this workspace lacked the full JDK release-symbol archive; GitHub Actions uses a full JDK 17.
- API screenshots include captured HTTP response transcripts and Swagger; Newman runs the supplied Postman collection in CLI form. No fabricated Postman GUI screenshots.
- The separately assigned [Wayline capstone](../Capstone_Project/README.md) is implemented and has its own [execution report](../Capstone_Project/screenshots/RUN-REPORT.md). The figures above describe the lab exercises only.

## Day-wise evidence

| Day | Verified activity | Execution evidence |
|---|---|---|
| 01 | REST CRUD executed; six HTTP requests verified; Newman Postman collection executed. | [screenshots](Day-01-Spring-REST/screenshots/) |
| 02 | Repository methods executed with H2 locally; real MySQL JPA and SQL verification completed on GitHub Actions. | [screenshots](Day-02-Spring-Data-JPA/screenshots/) |
| 03 | Pagination, sorting, department filter, JPQL and all three JPA relationships executed in H2 demo. | [screenshots](Day-03-JPA-Advanced/screenshots/) |
| 04 | Duplicate, missing and invalid payload exceptions returned 409, 404 and 400. | [screenshots](Day-04-Exception-Handling/screenshots/) |
| 05 | 6 Mockito/JUnit service tests and 2 MockMvc integration tests passed. | [screenshots](Day-05-Spring-Testing/screenshots/) |
| 06 | Swagger UI and OpenAPI document opened from running backend; GET /students executed in Swagger UI and HTTP 200 observed. | [screenshots](Day-06-OpenAPI/screenshots/) |
| 07 | Student, Course, Department and Marks modules returned actual monolith responses. | [screenshots](Day-07-Monolithic-Architecture/screenshots/) |
| 08 | All three independent Spring Boot services ran and passed CRUD with H2 and all 15 Newman collection assertions; separately, actual MySQL schemas were verified with stored and retrieved records in the GitHub Actions runner. | [screenshots](Day-08-Microservices/screenshots/) |
| 09 | All three services registered with Eureka; OpenFeign and LoadBalancer returned the Course Service result. | [screenshots](Day-09-Netflix-Eureka/screenshots/) |
| 10 | Direct and Gateway-based requests for student, course and marks routes returned HTTP 200. | [screenshots](Day-10-Spring-Cloud-Gateway/screenshots/) |
| 11 | Course Service stopped; fallback observed; actuator showed OPEN, HALF_OPEN and CLOSED during failure and recovery. | [screenshots](Day-11-Resilience4J/screenshots/) |
| 12 | A real Kafka 3.7.1 broker ran locally; student-events registration reached the Marks Service and was stored as a notification. | [screenshots](Day-12-Apache-Kafka/screenshots/) |
| 13 | Reviewed GenAI test scenarios, exception diagnosis, SQL verification, service review and full mini-project responses included. | [screenshots](Day-13-GenAI-Backend-Evaluation/screenshots/) |
| 14 | React Vite app built successfully and Welcome page was rendered. | [screenshots](Day-14-React-Setup/screenshots/) |
| 15 | Five student records rendered with reusable cards and components. | [screenshots](Day-15-React-Components/screenshots/) |
| 16 | Counter incremented, marks calculated (total 255, average 85, pass) and CSE search exercised. | [screenshots](Day-16-React-Props-State/screenshots/) |
| 17 | Events, refs, focus and submitted value exercised in running React app; class and useEffect mount/update/unmount runtime console logs captured. | [screenshots](Day-17-React-Events-Lifecycle/screenshots/) |
| 18 | Controlled registration submitted, uncontrolled input read; all five required errors, email and roll number validation confirmed. | [screenshots](Day-18-React-Forms/screenshots/) |
| 19 | HOC-wrapped lists rendered; render prop counter incremented. | [screenshots](Day-19-React-HOC-Render-Props/screenshots/) |
| 20 | Protected route redirected, Context login succeeded, and authenticated dashboard displayed actual student records. | [screenshots](Day-20-React-Context-Router/screenshots/) |
| 21 | Nested student profile navigation exercised; Node HTTP JSON endpoint plus one automated test passed. | [screenshots](Day-21-React-Routing-NodeJS/screenshots/) |
| 22 | React actual REST backend list/create/update/delete exercised; search verified against live API records; error and loading states implemented; MySQL-backed dashboard confirmed in GitHub Actions. | [screenshots](Day-22-React-API-Integration/screenshots/) |
| 24 | TypeScript compiled and executed; class/inheritance/interface/typed data demonstration printed results. | [screenshots](Day-24-TypeScript/screenshots/) |
| 25 | Angular CLI build succeeded; home/header/footer rendered. | [screenshots](Day-25-Angular-CLI/screenshots/) |
| 26 | Profile two-way binding and local update exercised. | [screenshots](Day-26-Angular-Data-Binding/screenshots/) |
| 27 | Department filter demonstrated structural directives, attribute directives and pipes. | [screenshots](Day-27-Angular-Directives-Pipes/screenshots/) |
| 28 | Parent/child selected student changed through EventEmitter. | [screenshots](Day-28-Angular-Component-Communication/screenshots/) |
| 29 | Child lifecycle toggle executed; captured console logs show hook execution. | [screenshots](Day-29-Angular-Lifecycle/screenshots/) |
| 30 | Service injection and local add, read-by-ID, update and delete exercised. | [screenshots](Day-30-Angular-Services-DI/screenshots/) |
| 31 | HttpClient received live students, the dynamic student page received backend data, and GitHub Actions confirmed actual MySQL student records displayed through the backend API. | [screenshots](Day-31-Angular-Routing-REST/screenshots/) |
| 32 | Template-driven and reactive forms submitted to real Spring Boot API; invalid fields displayed validation errors. | [screenshots](Day-32-Angular-Forms/screenshots/) |
| 33 | Angular Material table loaded live API records; dialog opened; add, edit, delete, search, sorting and pagination exercised. | [screenshots](Day-33-Angular-Material/screenshots/) |

## Follow-up audit
- See [EXERCISE-AUDIT.md](EXERCISE-AUDIT.md) for all 147 numbered prompts and the corresponding source/evidence directories.
- See [audit-runtime-results.json](audit-runtime-results.json) for the targeted repeat checks.
- Some screenshots combine several sub-exercises; installation, understanding and architecture prompts are documented in the source and guide. The original local React/Angular runtime evidence uses the H2 demo database; the follow-up GitHub Actions test successfully verifies both frontends against actual MySQL. Newman is the genuine Postman collection CLI, not a screenshot of the desktop application.

## Reproduction
Run the commands in each day’s README. The shared runnable React, Angular, and JPA projects avoid maintaining redundant dependencies; the related day folders provide source extracts linked to those projects.
