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

# Container will run with the H2 dev profile
EXPOSE 10000

ENTRYPOINT ["java","-Dspring.profiles.active=dev","-Dserver.port=10000","-jar","app.jar"]