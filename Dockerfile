# ── Stage 1: Build ────────────────────────────────────────────────────────────
# Use a Maven image to compile and package the app.
# "builder" is just a name we give this stage so Stage 2 can copy from it.
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy the dependency manifest first and download deps separately.
# Docker caches each layer — if pom.xml hasn't changed, this layer is reused
# and subsequent builds skip the slow download step entirely.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Now copy source and build. Tests are skipped here because they require
# a running database — run them locally before building the image.
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
# Start fresh with a minimal JRE image — no Maven, no source code, no build tools.
# This keeps the final image small (~200 MB vs ~600 MB) and reduces attack surface.
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Create a non-root user. Running as root inside a container is a security risk.
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copy only the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
