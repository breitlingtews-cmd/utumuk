FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /src
COPY utum-uk /src
RUN mvn -B -DskipTests -Pprod package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /src/utum-admin/target/utum-admin.jar /app/app.jar
ENV TZ=Asia/Shanghai
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=90s --retries=30 \
  CMD curl -fsS "http://127.0.0.1:8080/captchaImage" >/dev/null || exit 1
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "/app/app.jar"]
