# ---------- Stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-26 AS build
WORKDIR /app

# Copy only pom.xml first and download dependencies.
# Docker caches each step, so this step re-runs only when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Now copy the source code and build the jar.
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Stage 2: run the jar ----------
FROM eclipse-temurin:26-jre
WORKDIR /app

# Run as a non-root user (safer if the app is ever compromised).
RUN useradd --system --create-home appuser

COPY --from=build /app/target/*.jar app.jar
USER appuser

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]