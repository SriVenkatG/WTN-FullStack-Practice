# Day 07 - Monolithic Architecture

The [JPA application](../Day-02-Spring-Data-JPA) runs Student, Course, Department and Marks in one JVM and uses one database. Student depends on Course and Department; marks are stored in Student. See architecture.md. Monolith deployment is simple, but modules cannot be scaled or released independently; microservices are independently deployed, using network calls and separately owned data.

Capture your own successful output in screenshots/ after running the exercise.

The src folder shows this practical’s relevant source files. Run the linked integrated project to use its dependencies and shared files.
