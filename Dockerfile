FROM maven:3.9.8-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /build/target/*.jar /app/app.jar
COPY libNfiq2Api.so /app/lib/libNfiq2Api.so
COPY nist_plain_tir-ink.yaml /app/lib/nist_plain_tir-ink.yaml

ENV NFIQ2_LIBRARY_PATH=/app/lib/libNfiq2Api.so
EXPOSE 8080

ENTRYPOINT ["java", "-Dnfiq2.library.path=/app/lib/libNfiq2Api.so", "-jar", "/app/app.jar"]
