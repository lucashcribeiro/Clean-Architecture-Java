FROM maven:3.9.16-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY pom.xml .
COPY config config
COPY src src
COPY tests tests
RUN mvn -B -pl src/Web.Api -am -DskipTests package

FROM eclipse-temurin:25-jre
RUN groupadd --system app && useradd --system --gid app app
USER app
WORKDIR /app

COPY --from=build /workspace/src/Web.Api/target/web-api-1.0.0-exec.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
