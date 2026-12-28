# Requirement checklist

| Assigned requirement | Implementation / evidence |
|---|---|
| Passenger registration and login | AuthService + PassengerService; BCrypt, JWT, profile forms; browser registration and API verification |
| Bus and Operator Management | BusService, admin operator/bus CRUD and future-schedule-aware deactivation |
| Route and Schedule Management | RouteService; admin routes, schedule timing/overlap and fare validation |
| Bus Search | RouteService searches origin, destination and travel date; filtering and sorting in React |
| Seat Availability and Selection | BookingService real seat claims, visual coach layout, 1–6 seats, 10-minute hold, conflict prevention |
| Ticket Booking | BookingService creates and confirms reservation; authenticated owner and authoritative server-side fare |
| Online Payment | PaymentService test-mode UPI/card/net banking, decline/retry and persisted transaction reference |
| Cancellation and Refund | Before-departure cancellation, idempotent test refund and seat release |
| Booking History | Passenger history, filters, e-ticket details and admin booking view |
| Responsive frontend | React Router, mobile styles, form validation, protected routes and role-based navigation |
| Required seven microservices | Independent Maven applications / schemas |
| Service discovery & gateway | Eureka and Spring Cloud Gateway |
| Security | Spring Security, expiring signed JWT, role and ownership restrictions, private internal requests |
| MySQL, Hibernate, JPA and REST | Separate schemas and repositories; MySQL live integration |
| Kafka asynchronous communication | Booking outbox topic and idempotent NotificationService |
| Exception handling / validation | Shared ControllerAdvice, field validation, status-coded errors |
| Logging and Swagger | Service logs, Actuator health, per-service OpenAPI UI |
| JUnit and Mockito | Unit tests for JWT, Auth, Payment, Booking and PDF |
| Resilience4j | Internal service circuit breaker with unavailable-service errors and retry guidance |
| E-ticket download | Actual PDF generated server-side; confirmed bookings only |
| End-to-end evaluation | Automated GitHub Actions run and real browser/API/MySQL evidence |

Real payment processing and external SMS/email delivery are intentionally not claimed: a merchant account/provider credentials were not supplied. The implementation demonstrably exercises the entire reservation state flow in test mode.
