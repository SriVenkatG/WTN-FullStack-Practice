# Day 03 - JPA Advanced

Source: [JPA project](../Day-02-Spring-Data-JPA). GET /students/page?page=0&size=5&sort=studentName; change sort to marks and add department=CSE. JPQL: GET /students/merit?minimum=75. Create course and department at POST /academic/courses and /academic/departments (body {"name":"CSE"} or {"name":"Java"}). Attach using PUT /academic/students/1/department/1 and /academic/students/1/courses/1. PUT /academic/students/1/address with {"city":"Vijayawada","street":"Main Street","pinCode":"520001"}. Student, Address, Department, Course and AcademicController implement one-to-one, one-to-many and many-to-many.

Capture your own successful output in screenshots/ after running the exercise.

The src folder shows this practical’s relevant source files. Run the linked integrated project to use its dependencies and shared files.
