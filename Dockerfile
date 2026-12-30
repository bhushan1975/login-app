FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
RUN useradd -r app
COPY --from=build /app/target/login-api.jar /app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
