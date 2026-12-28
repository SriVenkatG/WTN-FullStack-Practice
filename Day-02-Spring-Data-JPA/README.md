# Day 02 - Spring Data JPA
Create the database using ../database/init.sql. Set DB_USER and DB_PASSWORD in your terminal. Run `mvn spring-boot:run`.
For a temporary H2 demo (no MySQL required), use `mvn spring-boot:run -Dspring-boot.run.profiles=demo`.
CRUD endpoints are at http://localhost:8080/students. Custom repository queries: /students/department/CSE, /students/name/Anu, /students/above/70.
Verify MySQL: `USE studentdb; SELECT * FROM student;`. Run `mvn test` for Days 04–05. Swagger is at /swagger-ui/index.html.
This project is extended for Days 03–07; each day has its own guide. Student IDs are supplied manually.
