FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mkdir -p src
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
RUN apk add --no-cache maven bash
COPY start.sh /app/start.sh
RUN chmod +x /app/start.sh
EXPOSE 8080
CMD ["/app/start.sh"]
