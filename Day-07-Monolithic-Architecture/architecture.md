# Monolithic architecture
```mermaid
flowchart TD
 Client --> REST[Spring REST Controllers]
 REST --> Student[Student module]
 REST --> Course[Course module]
 REST --> Department[Department module]
 REST --> Marks[Marks module]
 Student --> Course
 Student --> Department
 Marks --> Student
 Student --> DB[(studentdb)]
 Course --> DB
 Department --> DB
 Marks --> DB
```
