# Capstone execution evidence

GitHub Actions builds all applications, starts MySQL and Kafka, runs the real REST workflow, tests the React frontend in Chromium, and captures actual screenshots, a downloaded PDF ticket, and test/SQL transcripts. The workflow commits evidence only after the checks pass. The `RUN-REPORT.md` file summarizes a successful run when it has been generated.

No image-generation service is used for execution screenshots. Some command output is rendered as clearly labeled readable browser reports. The payment screen and payment references explicitly indicate test mode.

## Browser evidence

| Step | Captured output |
|---|---|
| 1 | [Home and route search](01-home-search.jpg) |
| 2 | [Passenger registration](02-passenger-registration.jpg) |
| 3 | [Search results](03-bus-search-results.jpg) |
| 4 | [Seat selection](04-seat-selection.jpg) |
| 5 | [Payment checkout](05-payment-checkout.jpg) |
| 6 | [Declined payment handling](06-payment-declined.jpg) |
| 7 | [Confirmed booking](07-booking-confirmed.jpg) |
| 8 | [Booking history](08-booking-history.jpg) |
| 9 | [Kafka confirmation notification](09-kafka-confirmation.jpg) |
| 10 | [Cancellation and refund](10-cancellation-refund.jpg) |
| 11 | [Kafka cancellation notification](11-kafka-cancellation.jpg) |
| 12 | [Administrator dashboard](12-admin-dashboard.jpg) |
| 13 | [Operator management](13-operator-management.jpg) |
| 14 | [Bus management](14-bus-management.jpg) |
| 15 | [Route management](15-route-management.jpg) |
| 16 | [Schedule management](16-schedule-management.jpg) |
| 17 | [Payment management](17-payment-records.jpg) |
| 18 | [Eureka service registry](18-eureka-service-registry.jpg) |
| 19 | [Swagger/OpenAPI](19-openapi-booking-service.jpg) |
| 20 | [Mobile layout](20-responsive-mobile.jpg) |

## Execution reports

- [Actual MySQL data](21-mysql-verification.jpg) and [SQL output](mysql-verification.txt)
- [JUnit / Mockito results](22-junit-mockito-tests.jpg) and [test report](junit-verification.json)
- [API verification](23-api-verification.jpg) and [assertion report](api-verification.json)
- [Browser test report](ui-verification.json)
- [Browser-downloaded e-ticket PDF](browser-e-ticket.pdf)
- [API-downloaded e-ticket PDF](api-e-ticket.pdf)
- [Successful run report](RUN-REPORT.md)
