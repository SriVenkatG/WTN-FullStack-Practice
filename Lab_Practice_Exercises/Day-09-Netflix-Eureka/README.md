# Day 09 - Eureka and OpenFeign
Run `mvn spring-boot:run` in eureka-server. Visit http://localhost:8761.
Start all three Day-08 services with EUREKA_ENABLED=true. GET http://localhost:8081/students/courses uses OpenFeign, service discovery and Spring Cloud LoadBalancer (no fixed Course URL).

## Execution results

All three services registered with Eureka; OpenFeign and LoadBalancer returned the Course Service result.

The following screenshots are included in the submission:

- [Eureka dashboard](screenshots/eureka-dashboard.jpg)
- [Feign discovery communication](screenshots/feign-discovery-communication.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
