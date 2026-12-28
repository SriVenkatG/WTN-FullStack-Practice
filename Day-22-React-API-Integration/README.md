# Day 22 - React API Integration

Start [React project](../Day-14-React-Setup/student-react-app) with npm install and npm run dev.

/api — ApiStudents.jsx fetches actual Student CRUD from Day-02 backend via Vite proxy, provides search, loading, errors, edit and delete. Start the Spring Boot JPA app first. Use npm run build to verify frontend.

The `src` folder contains the source files relevant to this exercise. To reproduce the results, run the linked shared application, which contains the complete dependencies and configuration.

## Execution results

React actual REST backend list/create/update/delete exercised; search verified against live API records; error and loading states implemented; MySQL-backed dashboard confirmed in GitHub Actions.

The following screenshots are included in the submission:

- [API request state](screenshots/api-request-state.jpg)
- [Live API student list](screenshots/live-api-student-list.jpg)
- [Live delete](screenshots/live-delete.jpg)
- [Live registration](screenshots/live-registration.jpg)
- [Live search](screenshots/live-search.jpg)
- [Live update](screenshots/live-update.jpg)
- [MySQL frontend](screenshots/mysql-frontend.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs. The [lab verification report](../VALIDATION.md) records the testing details.
