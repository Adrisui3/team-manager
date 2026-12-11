# Build stage: compile the Spring Boot application
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /workspace/app

# Cache the Maven distribution (via the wrapper) and dependencies
COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -DskipTests dependency:go-offline

# Copy source and build
COPY src ./src
RUN ./mvnw -B -DskipTests package

# Runtime stage: use a slim JRE image
FROM eclipse-temurin:25-jre
WORKDIR /app

# Copy the packaged Spring Boot jar from the builder image
COPY --from=builder /workspace/app/target/team-manager-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
