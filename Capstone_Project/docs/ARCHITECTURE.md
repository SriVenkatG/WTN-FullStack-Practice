# Architecture and data flow

## Service boundaries

```mermaid
flowchart LR
  Web[React passenger / admin UI] --> Gateway[API Gateway :8080]
  Gateway --> Auth[AuthService :8081]
  Gateway --> Passenger[PassengerService :8082]
  Gateway --> Bus[BusService :8083]
  Gateway --> Route[RouteService :8084]
  Gateway --> Booking[BookingService :8085]
  Gateway --> Payment[PaymentService :8086]
  Gateway --> Notify[NotificationService :8087]
  Eureka[Eureka :8761] -. discovery .- Gateway
  Eureka -. discovery .- Auth
  Eureka -. discovery .- Passenger
  Eureka -. discovery .- Bus
  Eureka -. discovery .- Route
  Eureka -. discovery .- Booking
  Eureka -. discovery .- Payment
  Eureka -. discovery .- Notify
  Auth -->|create profile| Passenger
  Route -->|coach lookup| Bus
  Route -->|reservation check| Booking
  Booking -->|schedule lookup| Route
  Booking -->|charge / refund / reconcile| Payment
  Booking -->|transactional outbox| Kafka[Kafka booking events]
  Kafka -->|idempotent consumer| Notify
  Auth --> A[(wayline_auth)]
  Passenger --> P[(wayline_passenger)]
  Bus --> B[(wayline_bus)]
  Route --> R[(wayline_route)]
  Booking --> BO[(wayline_booking)]
  Payment --> PA[(wayline_payment)]
  Notify --> N[(wayline_notification)]
```

## Case-study sequence

```mermaid
sequenceDiagram
  actor Passenger
  participant UI as React
  participant GW as Gateway
  participant Route as RouteService
  participant Book as BookingService
  participant Pay as PaymentService
  participant K as Kafka
  participant N as NotificationService
  Passenger->>UI: Search Vijayawada to Hyderabad
  UI->>GW: GET /api/routes/search
  GW->>Route: Find active future schedules
  Route-->>UI: Schedules
  Passenger->>UI: Select seats
  UI->>GW: POST /api/bookings/holds (JWT)
  GW->>Book: Hold seats
  Book->>Route: Fetch authoritative schedule and price
  Book->>Book: Transaction: insert booking and unique seat claims
  Book-->>UI: Reference, total, hold expiry
  Passenger->>UI: Approve test payment
  UI->>GW: POST /api/bookings/{reference}/pay
  GW->>Book: Pay owned booking
  Book->>Pay: Charge once by booking reference
  Pay-->>Book: Test transaction reference
  Book->>Book: Confirm and persist outbox event
  Book-->>UI: Confirmed reservation
  Book->>K: BOOKING_CONFIRMED event
  K->>N: Consume and persist notification
  UI->>Book: Download PDF through gateway
  Passenger->>UI: Request cancellation before departure
  Book->>Pay: Idempotent test refund
  Book->>Book: Cancel, release seats, store outbox event
  Book->>K: BOOKING_CANCELLED event
  K->>N: Persist cancellation notice
```

## Logical data model

```mermaid
erDiagram
  ACCOUNTS {
    string id PK
    string email UK
    string password_hash
    string role
  }
  PASSENGERS {
    string id PK
    string email UK
    string name
    string phone
  }
  OPERATORS ||--o{ BUSES : operates
  ROUTES ||--o{ SCHEDULES : schedules
  BUSES ||..o{ SCHEDULES : "bus snapshot"
  PASSENGERS ||..o{ BOOKINGS : owns
  SCHEDULES ||..o{ BOOKINGS : "trip snapshot"
  BOOKINGS ||--o{ SEAT_CLAIMS : occupies
  BOOKINGS ||..o| PAYMENTS : "booking reference"
  BOOKINGS ||--o{ BOOKING_OUTBOX : emits
  BOOKINGS ||..o{ NOTIFICATIONS : references
  BOOKINGS {
    string reference PK
    string passenger_id
    long schedule_id
    string status
    decimal total
    instant expires_at
  }
  SEAT_CLAIMS {
    string id PK
    long schedule_id
    int seat_number
    string booking_reference
  }
  PAYMENTS {
    string booking_reference PK
    string passenger_id
    decimal amount
    string status
    string transaction_reference
    string refund_reference
  }
```

Dashed relationships cross service-owned databases and are logical IDs, not cross-schema foreign keys. Database uniqueness enforces a single seat claim per schedule and seat. Booking status changes are locked transactionally. The payment service uses the booking reference as an idempotency key; expired holds are reconciled with the payment service before release. The saga is not a distributed ACID transaction: on network or process failure, retries and reconciliation reduce uncertainty. Production deployment would additionally use an audited settlement and hold-recovery job, immutable migrations, and consistent per-service databases/users.

## Security

Public routes: registration, login, search/cities and seat availability. Passenger routes require a signed, expiration-checked HS256 JWT, with ownership checks on bookings, payments, and notifications. Admin routes require ADMIN. Passwords use BCrypt. Internal service-only paths require the private service key and aren't routed by the gateway. Gateway strips an externally supplied internal key. Local Docker ports are bound to loopback; use TLS and private service networking for hosted deployment.
