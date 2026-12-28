# Day 12 - Kafka
Run `docker compose up -d kafka` in the `Lab_Practice_Exercises` folder. The producer declares student-events. Use LAB_KAFKA_ENABLED=true in Student Service and Marks Service before starting them. POST a student at localhost:8081/students and visit GET localhost:8083/marks/notifications. The consumer logs and stores the registration notice. Optional topic listing: `docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092`.
Uses an asynchronous producer; for production reliability an outbox/retry strategy is needed.

## Execution results

A real Kafka 3.7.1 broker ran locally; student-events registration reached the Marks Service and was stored as a notification.

The following screenshots are included in the submission:

- [Student event producer consumer](screenshots/student-event-producer-consumer.jpg)

See the [execution evidence index](screenshots/README.md) for all saved outputs, including the corresponding output transcripts. The [lab verification report](../VALIDATION.md) records the testing details.
