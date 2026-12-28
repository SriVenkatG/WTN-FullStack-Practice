# Day 10 - API Gateway
Stop the Day-02 app occupying port 8080. Start Eureka, the three registered services, then run `mvn spring-boot:run` inside api-gateway. Compare http://localhost:8081/students and http://localhost:8080/api/students. Other routes: /api/courses and /api/marks. Gateway finds services by Eureka logical names.

## Execution results

Direct and Gateway-based requests for student, course and marks routes returned HTTP 200.

The following screenshots are included in the submission:

- [Direct versus gateway](screenshots/direct-versus-gateway.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
