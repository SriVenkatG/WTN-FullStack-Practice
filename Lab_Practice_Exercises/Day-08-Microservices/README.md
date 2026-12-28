# Day 08 - Independent services
The student-service (8081), course-service (8082), and marks-service (8083) are separate Spring Boot applications. Create schemas using ../database/init.sql. Run each in its own terminal using `mvn spring-boot:run`. For H2 demo use `mvn spring-boot:run -Dspring-boot.run.profiles=demo`. Import the Postman collection.
Eureka and Kafka are disabled by default for this independent-service exercise. Enable them when practicing later days.

## Execution results

All three independent Spring Boot services ran and passed CRUD with H2 and all 15 Newman collection assertions; separately, actual MySQL schemas were verified with stored and retrieved records in the GitHub Actions runner.

The following screenshots are included in the submission:

- [Course service CRUD](screenshots/course-service-crud.jpg)
- [Delete courses](screenshots/delete-courses.jpg)
- [Delete marks](screenshots/delete-marks.jpg)
- [Delete students](screenshots/delete-students.jpg)
- [Independent services Newman](screenshots/independent-services-newman.jpg)
- [Marks service CRUD](screenshots/marks-service-crud.jpg)
- [MySQL independent schemas](screenshots/mysql-independent-schemas.jpg)
- [Student service CRUD](screenshots/student-service-crud.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
