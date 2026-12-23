# Multi-stage build for Campus Placement Management Portal
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN mkdir -p /app/uploads/resumes /app/logs
COPY --from=build /app/target/campus-placement-portal-1.0.0.jar app.jar

EXPOSE 8080
ENV PORT=8080
ENV DB_URL=jdbc:mysql://mysql:3306/campus_placement_portal?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
ENV DB_USERNAME=root
ENV DB_PASSWORD=root

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
