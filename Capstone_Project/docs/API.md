# REST API guide

Base URL: `http://localhost:8080/api`. Use `Authorization: Bearer <token>` for protected endpoints. All request bodies are JSON. Swagger is available per service on ports 8081–8087. The API Gateway never routes `/internal/**`.

| Method & relative path | Role | Purpose |
|---|---|---|
| POST /auth/register | Public | name, email, phone, password; creates passenger |
| POST /auth/login | Public | email/password; JWT and profile identity |
| GET /auth/me | Authenticated | Current identity and role |
| GET, PUT /passengers/me | Passenger | Read/update profile |
| GET /passengers | Admin | Passenger list |
| GET, POST /buses/operators | Admin | List/create transport operators |
| PUT, DELETE /buses/operators/{id} | Admin | Update/deactivate operator |
| GET, POST /buses | Admin | List/create buses |
| PUT, DELETE /buses/{id} | Admin | Update/deactivate bus |
| GET, POST /routes | Admin | List/create routes |
| PUT, DELETE /routes/{id} | Admin | Update/deactivate route |
| GET /routes/cities | Public | Active cities |
| GET /routes/search?origin=Vijayawada&destination=Hyderabad&date=YYYY-MM-DD | Public | Search future schedules |
| GET, POST /routes/schedules | Admin | List/create schedules |
| PUT, DELETE /routes/schedules/{id} | Admin | Update/deactivate eligible schedules |
| GET /bookings/seats?scheduleId=ID | Public | Capacity and occupied seats |
| POST /bookings/holds | Passenger | scheduleId, seats[], passengerName |
| POST /bookings/{reference}/pay | Passenger owner | method ("UPI", "CARD", "NET_BANKING"), approve (test-mode boolean) |
| GET /bookings/me | Passenger | Booking history |
| GET /bookings/{reference} | Owner/Admin | Booking details |
| GET /bookings/{reference}/ticket | Owner/Admin | Confirmed booking PDF |
| POST /bookings/{reference}/cancel | Passenger owner | Cancellation/refund |
| GET /bookings | Admin | Booking records |
| GET /payments/{reference} | Owner/Admin | Payment status |
| GET /payments | Admin | Payment records |
| GET /notifications/me | Passenger | Kafka-backed inbox |
| PUT /notifications/{id}/read | Passenger owner | Mark read |

Status codes: 200/201/204 success; 400 validation or declined test payment; 401 missing/expired JWT or incorrect login; 403 forbidden; 404 missing record; 409 duplicate seat or invalid reservation state; 503 unavailable downstream service.

Run the seed script before testing search. The Postman collection uses local variables and saves the passenger JWT and reservation reference from actual responses. Import the collection, set `passengerPassword` to a test password of at least 8 characters and `travelDate` to a seeded day, and use a free seat number. Admin requests require the admin password from your private environment.
