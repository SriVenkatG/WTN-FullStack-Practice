# Wayline — Online Bus Ticket Reservation System

Wipro TalentNext Phase 2 | Individual Capstone Project 14. A passenger can search real schedules in the application's database, inspect a coach's seat map, reserve seats, complete a test payment, download a PDF e-ticket, view booking history and cancel a reservation. An administrator maintains operators, buses, routes and schedules and reviews bookings and payments.

## Run the complete application

Requirements: Docker Desktop / Docker Engine with Compose, Python 3 (for the optional data seed), and about 6 GB free RAM. The repository contains source code, not bundled build dependencies.

1. In a terminal open this folder, then generate unique credentials:

   ```bash
   python scripts/configure.py
   ```

   The script safely generates private random credentials in `.env` and will not overwrite an existing file. Alternatively, copy `.env.example` to `.env` and fill all blank values yourself. Keep the file private and do not commit it.

2. Start the nine backend applications, MySQL, Kafka and the frontend:

   ```bash
   docker compose up -d --build
   docker compose ps
   ```

   The first build can take several minutes. Allow Eureka and its clients time to register. If desired, monitor `docker compose logs -f`.

3. Load fictional operators, coaches, routes and schedules for the next three days:

   ```bash
   python scripts/seed.py
   ```

4. Open **http://localhost:3000**. Register a passenger account, search Vijayawada to Hyderabad for tomorrow, choose one or more seats, and complete the clearly labeled test-payment workflow.

5. For administration, sign in with the `ADMIN_EMAIL` and `ADMIN_PASSWORD` from your local `.env`. Only administrators can modify the transport network. Sign out before creating a passenger account.

6. Shut down with `docker compose down`. Database data stays in the named volumes. Use `docker compose down -v` only if you deliberately want to erase all local data and start over.

## Architecture

| Application | Port | Responsibility |
|---|---:|---|
| Discovery Server | 8761 | Eureka registration and discovery |
| API Gateway | 8080 | Service-discovery routing; removes client-supplied internal service key |
| AuthService | 8081 | Registration, BCrypt passwords, signed expiring JWTs |
| PassengerService | 8082 | Passenger profiles and admin passenger listing |
| BusService | 8083 | Operators and fleet CRUD/deactivation |
| RouteService | 8084 | Routes, schedules, fare, search and conflict checks |
| BookingService | 8085 | Seat inventory, holds, reservation orchestration, ticket PDF, cancellation |
| PaymentService | 8086 | Idempotent test payment and refund records |
| NotificationService | 8087 | Persistent in-app Kafka notifications |
| React frontend | 3000 (Docker), 5173 (Vite) | Passenger and operations dashboards |

Each business service is a separate Spring Boot Maven module and owns a separate MySQL schema. The common library shares security, validation, remote-call and API documentation code without sharing business data. Booking events use a durable database outbox and Kafka. The consumer deduplicates events. Seat claims have a database uniqueness constraint, so two passengers cannot reserve the same seat at once. Internal service calls use Eureka, a private header and a Resilience4j circuit breaker; external API requests use authenticated JWTs.

- [Architecture and diagrams](docs/ARCHITECTURE.md)
- [Requirement and evaluation checklist](docs/REQUIREMENTS.md)
- [REST API guide](docs/API.md)
- [Database schema creation](database/init.sql)
- [Postman collection](postman/Wayline.postman_collection.json)
- [Execution evidence](screenshots/)
- [GitHub Actions verification workflow](../.github/workflows/capstone-verification.yml)
- [Successful end-to-end verification run](https://github.com/SriVenkatG/WTN_Phase2_2300031666/actions/runs/52298633602)

## Develop without rebuilding containers

Start MySQL 8 and Kafka 3.7+ locally, create the seven schemas via `database/init.sql`, and give the configured `DB_USER` access to them. Export `DB_PASSWORD`, `JWT_SECRET`, `INTERNAL_KEY`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` and optionally `DB_USER`, `DB_HOST`, `KAFKA_BOOTSTRAP`, `EUREKA_URL`. JDK 17, Maven 3.9 and Node 22 are recommended.

```bash
mvn -f backend/pom.xml clean verify
npm ci --prefix frontend
npm run build --prefix frontend
```

Start Discovery Server first, then the seven business JARs and API Gateway in independent terminals, using `java -jar backend/<service>/target/<service>-1.0.0.jar`. Start the React app with `npm run dev --prefix frontend` and open http://localhost:5173. The Vite proxy sends requests through the gateway. Run the seed after the services register.

Swagger UI: http://localhost:8081/swagger-ui.html through http://localhost:8087/swagger-ui.html (one document per business service). Eureka UI: http://localhost:8761.

## Important operating boundaries

- Payment/refund integration is a functioning **test-mode simulator** with persisted states, unique references, failure/retry behaviour and refunds. It never asks for card/UPI credentials or moves real money. A live provider requires merchant credentials, signed webhook handling, reconciliation and provider-specific compliance; none were supplied.
- Cancellation policy for this implementation: full test refund before departure, no cancellation after departure. Holds expire after 10 minutes. A confirmed reservation retains its seats until cancelled.
- Notifications are persisted in the passenger's in-app inbox. No external SMS/email is sent.
- Demo data uses fictional operators and passengers. Dates are created relative to the day the seed script runs, so the case study remains runnable.
- The application is an academic end-to-end implementation, not a certified commercial service. Production hardening would include TLS, secret management, migrations, rate limiting, fleet/schedule synchronization, monitoring, secure refresh-token handling and independent security/payment review.
