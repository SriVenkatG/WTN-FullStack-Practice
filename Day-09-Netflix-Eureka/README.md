# Day 09 - Eureka and OpenFeign
Run `mvn spring-boot:run` in eureka-server. Visit http://localhost:8761.
Start all three Day-08 services with EUREKA_ENABLED=true. GET http://localhost:8081/students/courses uses OpenFeign, service discovery and Spring Cloud LoadBalancer (no fixed Course URL).
