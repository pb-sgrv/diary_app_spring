FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
COPY web web
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN mkdir -p /app/data/photos && chown -R 10001:10001 /app/data
COPY --from=build /src/target/diary_app_spring-*.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
