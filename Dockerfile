# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy the pom.xml and resolve dependencies first (caches the layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the application
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Create a minimal runtime image
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the compiled JAR from the build stage
COPY --from=build /app/target/page-pulse-0.0.1-SNAPSHOT.jar app.jar

# Render will inject the PORT environment variable dynamically
EXPOSE 8080

# Start the application
ENTRYPOINT ["java", "-jar", "app.jar"]
