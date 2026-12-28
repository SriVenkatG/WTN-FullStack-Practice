# Day 11 - Circuit Breaker
See Day-08 student-service: CourseLookupController and application.properties. With Eureka running and Course Service up, GET /students/courses returns available=true. Stop Course Service; make at least 4 calls. Observe fallback, then /actuator/circuitbreakers. After 10 seconds, restart Course Service and make 2 trial calls. Observe CLOSED, OPEN, HALF_OPEN and return to CLOSED. Service registry heartbeat and caching may delay discovery during a repeat run.

The `src` folder contains the source files relevant to this exercise. To reproduce the results, run the linked shared application, which contains the complete dependencies and configuration.

## Execution results

Course Service stopped; fallback observed; actuator showed OPEN, HALF_OPEN and CLOSED during failure and recovery.

The following screenshots are included in the submission:

- [Circuit fallback open](screenshots/circuit-fallback-open.jpg)
- [Half open and recovery](screenshots/half-open-and-recovery.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
