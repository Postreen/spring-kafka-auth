FROM gradle:8.7-jdk21 AS build

WORKDIR /app
COPY . .

RUN chmod +x gradlew && ./gradlew :notification-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/notification-service/build/libs/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java","-jar","app.jar"]