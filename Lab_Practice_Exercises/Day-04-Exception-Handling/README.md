# Day 04 - Exception Handling

Source: [JPA project](../Day-02-Spring-Data-JPA). See StudentService, GlobalExceptionHandler, Student and StudentController. Try GET /students/999 (404), duplicate POST (409), POST invalid name/email/marks (400). @RestControllerAdvice is @ControllerAdvice plus @ResponseBody.

The `src` folder contains the source files relevant to this exercise. To reproduce the results, run the linked shared application, which contains the complete dependencies and configuration.

## Execution results

Duplicate, missing and invalid payload exceptions returned 409, 404 and 400.

The following screenshots are included in the submission:

- [Validation and exceptions](screenshots/validation-and-exceptions.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
