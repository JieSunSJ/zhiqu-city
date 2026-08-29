# 在 backend/ 目录上下文构建
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY zhiqusocial-common/pom.xml zhiqusocial-common/
COPY zhiqusocial-pojo/pom.xml zhiqusocial-pojo/
COPY zhiqusocial-mapper/pom.xml zhiqusocial-mapper/
COPY zhiqusocial-service/pom.xml zhiqusocial-service/
COPY zhiqusocial-web/pom.xml zhiqusocial-web/

RUN mvn -B -q -pl zhiqusocial-web -am dependency:go-offline || true

COPY zhiqusocial-common zhiqusocial-common
COPY zhiqusocial-pojo zhiqusocial-pojo
COPY zhiqusocial-mapper zhiqusocial-mapper
COPY zhiqusocial-service zhiqusocial-service
COPY zhiqusocial-web zhiqusocial-web

RUN mvn -B -pl zhiqusocial-web -am -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/zhiqusocial-web/target/zhiqusocial-web-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
