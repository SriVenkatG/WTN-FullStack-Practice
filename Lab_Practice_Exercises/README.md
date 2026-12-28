# Lab Practice Exercises

Wipro TalentNext Phase 2 hands-on lab work. The same Student Management System grows from REST to JPA, microservices and two frontends. Each day folder includes a guide, relevant source and captured execution evidence. Each daily README links directly to its existing screenshots.

## Prerequisites
Java 17 or 21, Maven 3.9+, Node.js 20 or 22 LTS, npm, MySQL 8, Postman and Docker (for Kafka). The H2 demo profile is only for temporary testing without MySQL; MySQL is the main lab database.

## Lab index
- [Day 01 Spring REST](Day-01-Spring-REST/README.md)
- [Day 02 Spring Data JPA](Day-02-Spring-Data-JPA/README.md)
- [Day 03 JPA Advanced](Day-03-JPA-Advanced/README.md)
- [Day 04 Exception Handling](Day-04-Exception-Handling/README.md)
- [Day 05 Spring Testing](Day-05-Spring-Testing/README.md)
- [Day 06 OpenAPI](Day-06-OpenAPI/README.md)
- [Day 07 Monolithic Architecture](Day-07-Monolithic-Architecture/README.md)
- [Day 08 Microservices](Day-08-Microservices/README.md)
- [Day 09 Netflix Eureka](Day-09-Netflix-Eureka/README.md)
- [Day 10 Spring Cloud Gateway](Day-10-Spring-Cloud-Gateway/README.md)
- [Day 11 Resilience4J](Day-11-Resilience4J/README.md)
- [Day 12 Apache Kafka](Day-12-Apache-Kafka/README.md)
- [Day 13 GenAI Backend Evaluation](Day-13-GenAI-Backend-Evaluation/README.md)
- [Day 14 React Setup](Day-14-React-Setup/README.md)
- [Day 15 React Components](Day-15-React-Components/README.md)
- [Day 16 React Props State](Day-16-React-Props-State/README.md)
- [Day 17 React Events Lifecycle](Day-17-React-Events-Lifecycle/README.md)
- [Day 18 React Forms](Day-18-React-Forms/README.md)
- [Day 19 React HOC Render Props](Day-19-React-HOC-Render-Props/README.md)
- [Day 20 React Context Router](Day-20-React-Context-Router/README.md)
- [Day 21 React Routing NodeJS](Day-21-React-Routing-NodeJS/README.md)
- [Day 22 React API Integration](Day-22-React-API-Integration/README.md)
- [Day 24 TypeScript](Day-24-TypeScript/README.md)
- [Day 25 Angular CLI](Day-25-Angular-CLI/README.md)
- [Day 26 Angular Data Binding](Day-26-Angular-Data-Binding/README.md)
- [Day 27 Angular Directives Pipes](Day-27-Angular-Directives-Pipes/README.md)
- [Day 28 Angular Component Communication](Day-28-Angular-Component-Communication/README.md)
- [Day 29 Angular Lifecycle](Day-29-Angular-Lifecycle/README.md)
- [Day 30 Angular Services DI](Day-30-Angular-Services-DI/README.md)
- [Day 31 Angular Routing REST](Day-31-Angular-Routing-REST/README.md)
- [Day 32 Angular Forms](Day-32-Angular-Forms/README.md)
- [Day 33 Angular Material](Day-33-Angular-Material/README.md)

The supplied document's sample places TypeScript at Day 24 and Angular CLI at Day 25. Day 23 is not separately described, so no invented exercise was added.

## Run the main lab applications
Run the commands from `Lab_Practice_Exercises/`, unless a specific exercise folder is named.

1. Initialize MySQL schemas: execute database/init.sql. Configure DB_USER and DB_PASSWORD locally.
2. Day 01 REST: run mvn spring-boot:run from Day-01-Spring-REST.
3. Day 02–07 JPA: stop Day 01, run mvn spring-boot:run from Day-02-Spring-Data-JPA. For temporary H2 testing use -Dspring-boot.run.profiles=demo. Run mvn test for JUnit and MockMvc.
4. Day 08–13: start Eureka, the three services and API Gateway in separate terminals, then enable Kafka as described in the guides. Stop the monolith when starting the gateway (port 8080).
5. React: cd Day-14-React-Setup/student-react-app, npm install, npm run dev.
6. Angular: cd Day-25-Angular-CLI/student-angular-app, npm install, npm start.
7. Both frontend integrated dashboards reach the Day 02 JPA backend on port 8080; stop the gateway first.
8. Import postman/Student-Management.postman_collection.json. Use a fresh database for test sequences or adjust record IDs. For generated course and mark IDs, update the Postman variables.

## Execution evidence

See [VALIDATION.md](VALIDATION.md) for the verified day-wise results and [EXERCISE-AUDIT.md](EXERCISE-AUDIT.md) for the mapping of all 147 numbered lab exercises. Each day’s screenshots folder contains captured output. The MySQL verification workflow runs the actual database on GitHub Actions.

## Submission folders
- [Database SQL](database/)
- [Postman collection](postman/)
- [Backend architecture](Day-13-GenAI-Backend-Evaluation/architecture.md)
- [Validation report](VALIDATION.md)
- [Individual capstone — Wayline Online Bus Ticket Reservation System](../Capstone_Project/README.md).
