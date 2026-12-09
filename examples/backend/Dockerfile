# Build stage: compile and package the application into one runnable jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Test Resources are only for tests/dev, not for building the production jar
RUN mvn -B -q package -DskipTests -Dmicronaut.test.resources.enabled=false

# Run stage: only the JRE and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/library-api-1.0.0.jar app.jar
ENV MICRONAUT_ENVIRONMENTS=prod
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
