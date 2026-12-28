# Day 03 - JPA Advanced

Run the shared [Spring Data JPA project](../Day-02-Spring-Data-JPA) following its setup instructions. The `src` folder contains the source files relevant to this exercise; the shared project provides the complete dependencies and configuration.

## Exercises

- Pagination: `GET /students/page?page=0&size=5&sort=studentName`.
- Sorting and filtering: change `sort` to `marks` and add `department=CSE` to the request.
- JPQL: `GET /students/merit?minimum=75`.
- One-to-many: create a department with `POST /academic/departments` (body `{"name":"CSE"}`), then attach a student using `PUT /academic/students/1/department/1`.
- Many-to-many: create a course with `POST /academic/courses` (body `{"name":"Java"}`), then attach it using `PUT /academic/students/1/courses/1`.
- One-to-one: attach an address using `PUT /academic/students/1/address` with body `{"city":"Vijayawada","street":"Main Street","pinCode":"520001"}`.

Student, Address, Department, Course and AcademicController implement the entity relationships. When repeating the exercise, use IDs that exist in your database.

## Execution results

Pagination, sorting, department filter, JPQL and all three JPA relationships executed in H2 demo.

The following screenshots are included in the submission:

- [Entity relationships](screenshots/entity-relationships.jpg)
- [Pagination sorting JPQL](screenshots/pagination-sorting-jpql.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
