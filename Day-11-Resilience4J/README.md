# Day 11 - Circuit Breaker
See Day-08 student-service: CourseLookupController and application.properties. With Eureka running and Course Service up, GET /students/courses returns available=true. Stop Course Service; make at least 4 calls. Observe fallback, then /actuator/circuitbreakers. After 10 seconds, restart Course Service and make 2 trial calls. Observe CLOSED, OPEN, HALF_OPEN and return to CLOSED. Service registry heartbeat/caching may delay discovery; do not claim the test passed until observed.

The src folder shows this practical’s relevant source files. Run the linked integrated project to use its dependencies and shared files.
