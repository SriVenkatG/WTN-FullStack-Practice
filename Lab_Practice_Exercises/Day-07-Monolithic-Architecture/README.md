# Day 07 - Monolithic Architecture

The [JPA application](../Day-02-Spring-Data-JPA) runs Student, Course, Department and Marks in one JVM and uses one database. Student depends on Course and Department; marks are stored in Student. See architecture.md. Monolith deployment is simple, but modules cannot be scaled or released independently; microservices are independently deployed, using network calls and separately owned data.

The `src` folder contains the source files relevant to this exercise. To reproduce the results, run the linked shared application, which contains the complete dependencies and configuration.

## Execution results

Student, Course, Department and Marks modules returned actual monolith responses.

The following screenshots are included in the submission:

- [Four monolith modules](screenshots/four-monolith-modules.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
