# Build stage: compile and package the app with Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Run stage: only the JRE and the jar, running as a non-root user
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 modicash
COPY --from=build /app/target/modicash-*.jar app.jar
USER modicash
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
