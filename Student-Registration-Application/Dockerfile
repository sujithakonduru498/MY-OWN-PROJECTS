
# ==========================================
# Stage 1: Build application using Maven
# ==========================================
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy Maven project source
COPY . .

# Module to build, supplied during docker build
ARG MODULE_PATH

# Build selected module and its dependencies
RUN mvn -B -DskipTests -pl ${MODULE_PATH} -am clean package

# ==========================================
# Stage 2: Run application using Java 21
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Executable JAR path, supplied during docker build
ARG APP_JAR

COPY --from=build /workspace/${APP_JAR} app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
