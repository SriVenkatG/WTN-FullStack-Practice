# Day 12 - Kafka
Run `docker compose up -d kafka` in the repository root. The producer declares student-events. Use LAB_KAFKA_ENABLED=true in Student Service and Marks Service before starting them. POST a student at localhost:8081/students and visit GET localhost:8083/marks/notifications. The consumer logs and stores the registration notice. Optional topic listing: `docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092`.
Uses an asynchronous producer; for production reliability an outbox/retry strategy is needed.
