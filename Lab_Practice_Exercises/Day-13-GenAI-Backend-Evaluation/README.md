# Day 13 - GenAI and backend evaluation
Practice prompts and reviewed results:

1. Ask: Generate REST test cases for Student CRUD. Expected cases: valid POST -> 201; duplicate ID -> 409; invalid email -> 400; missing student -> 404; successful DELETE -> 204. The recorded backend evaluation and collection evidence are linked below and in [Day 08](../Day-08-Microservices/screenshots/).
2. Ask: Explain a MySQL Communications link failure. Check that MySQL is running, port 3306 and JDBC URL are correct, then verify credentials and schema. Inspect root cause in server log.
3. Ask: Write SQL to filter CSE students, order by marks and count department records. See ../database/queries.sql; the actual MySQL query results are included in the execution evidence below.
4. Ask: Review StudentService. Keep controller HTTP logic separate; validate marks; reject duplicate IDs. Handle concurrent insert conflicts at the DB constraint and consider a DTO to prevent unintended relationship edits.
5. Backend mini-project: combine Days 08–12, the Postman collection, database scripts, and Swagger; run unit tests with mvn test. See architecture diagram in this folder (architecture.md).

## Execution results

Reviewed GenAI test scenarios, exception diagnosis, SQL verification, service review and full mini-project responses included.

The following screenshots are included in the submission:

- [Backend evaluation](screenshots/backend-evaluation.jpg)
- [MySQL verified queries](screenshots/mysql-verified-queries.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
