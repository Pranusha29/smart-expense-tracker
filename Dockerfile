# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -q -DskipTests package

# ---------- Run stage ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/target/smart-expense-tracker-1.0.0.jar app.jar

# Use H2 dev profile in the cloud
ENV SPRING_PROFILES_ACTIVE=dev
# Render will set PORT; map it to Spring Boot
ENV SERVER_PORT=8080

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]