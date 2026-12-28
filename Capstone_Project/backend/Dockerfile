FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -B -DskipTests package
FROM eclipse-temurin:17-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /build/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
ENTRYPOINT ["java","-Xms64m","-Xmx320m","-jar","app.jar"]
