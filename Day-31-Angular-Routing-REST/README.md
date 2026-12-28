# Day 31 - Angular Routing REST

Run [Angular project](../Day-25-Angular-CLI/student-angular-app) with npm install and npm start.

/home, /students, /students/:id, /add-student — RouterLink and RouterOutlet. StudentApiService uses HttpClient with proxy; run Day-02 backend and observe loading/data/error.

The `src` folder contains the source files relevant to this exercise. To reproduce the results, run the linked shared application, which contains the complete dependencies and configuration.

## Execution results

HttpClient received live students, the dynamic student page received backend data, and GitHub Actions confirmed actual MySQL student records displayed through the backend API.

The following screenshots are included in the submission:

- [HttpClient request state](screenshots/httpclient-request-state.jpg)
- [Live dynamic student](screenshots/live-dynamic-student.jpg)
- [Live HttpClient students](screenshots/live-httpclient-students.jpg)
- [MySQL frontend](screenshots/mysql-frontend.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
