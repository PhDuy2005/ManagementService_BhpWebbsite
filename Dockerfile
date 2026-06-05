# syntax=docker/dockerfile:1

FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /workspace

COPY ManagementService/ ./ManagementService/
COPY proto/ ./proto/

WORKDIR /workspace/ManagementService
RUN sed -i 's/\r$//' gradlew \
    && chmod +x gradlew \
    && ./gradlew clean bootJar --no-daemon

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN useradd --create-home --shell /usr/sbin/nologin spring
COPY --from=build /workspace/ManagementService/build/libs/*.jar /app/app.jar

USER spring
EXPOSE 8081 9092
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

