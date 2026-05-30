FROM eclipse-temurin:17-jdk AS builder
WORKDIR /build

COPY gradlew .
COPY gradle/ gradle/
COPY settings.gradle .
COPY build.gradle .

COPY common-library/ common-library/
COPY common-starter/ common-starter/
COPY security-starter/ security-starter/
COPY eureka-server/ eureka-server/

RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    sed -i 's/\r$//' gradlew && chmod +x gradlew && \
    ./gradlew :eureka-server:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /build/eureka-server/build/libs/*.jar app.jar

ENV SERVER_PORT=8761
EXPOSE 8761

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Dserver.port=${SERVER_PORT}", \
  "-jar", "app.jar"]
