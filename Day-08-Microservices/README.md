# Day 08 - Independent services
The student-service (8081), course-service (8082), and marks-service (8083) are separate Spring Boot applications. Create schemas using ../database/init.sql. Run each in its own terminal using `mvn spring-boot:run`. For H2 demo use `mvn spring-boot:run -Dspring-boot.run.profiles=demo`. Import the Postman collection.
Eureka and Kafka are disabled by default for this independent-service exercise. Enable them when practicing later days.
