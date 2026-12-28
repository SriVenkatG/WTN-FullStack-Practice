# Backend mini-project architecture
```mermaid
flowchart LR
    Client --> Gateway[Gateway :8080]
    Gateway --> Student[Student :8081]
    Gateway --> Course[Course :8082]
    Gateway --> Mark[Marks :8083]
    Eureka[Discovery :8761] -. registry .- Gateway
    Eureka -. registry .- Student
    Eureka -. registry .- Course
    Eureka -. registry .- Mark
    Student -->|OpenFeign and Circuit Breaker| Course
    Student --> StudentDB[(student_service)]
    Course --> CourseDB[(course_service)]
    Mark --> MarksDB[(marks_service)]
    Student -->|registration| Kafka[student-events]
    Kafka --> Mark
```
