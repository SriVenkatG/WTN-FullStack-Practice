# Day 02 - Spring Data JPA
Create the database using ../database/init.sql. Set DB_USER and DB_PASSWORD in your terminal. Run `mvn spring-boot:run`.
For a temporary H2 demo (no MySQL required), use `mvn spring-boot:run -Dspring-boot.run.profiles=demo`.
CRUD endpoints are at http://localhost:8080/students. Custom repository queries: /students/department/CSE, /students/name/Anu, /students/above/70.
Verify MySQL: `USE studentdb; SELECT * FROM student;`. Run `mvn test` for Days 04–05. Swagger is at /swagger-ui/index.html.
This project is extended for Days 03–07; each day has its own guide. Student IDs are supplied manually.

## Execution results

Repository methods executed with H2 locally; real MySQL JPA and SQL verification completed on GitHub Actions.

The following screenshots are included in the submission:

- [JPA repository queries](screenshots/jpa-repository-queries.jpg)
- [MySQL verified](screenshots/mysql-verified.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
