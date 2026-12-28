# Day 10 - API Gateway
Stop the Day-02 app occupying port 8080. Start Eureka, the three registered services, then run `mvn spring-boot:run` inside api-gateway. Compare http://localhost:8081/students and http://localhost:8080/api/students. Other routes: /api/courses and /api/marks. Gateway finds services by Eureka logical names.
