FROM gradle:8.7-jdk21 AS build
WORKDIR /app

COPY . .

RUN chmod +x gradlew
RUN ./gradlew :auth-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY auth-service/build/libs/*.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]