# =====================================================================
# MicroInternships — Dockerfile multi-stage
# Universidad de Santander · Programación Web · 2026
#
# Estrategia: dos etapas separadas para reducir el tamaño de la imagen
# final y NO incluir Maven/JDK en producción (solo JRE).
# =====================================================================

# ── Etapa 1: compilación con Maven + JDK ────────────────────────────
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copiar pom.xml primero: aprovecha caché de capas de Docker.
# Si las dependencias no cambian, no se vuelven a descargar.
COPY pom.xml .
RUN mvn dependency:go-offline -B -q

# Copiar el código fuente y compilar (sin tests para acelerar el build)
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Etapa 2: imagen de producción (solo JRE, mucho más liviana) ──────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Usuario no root: buena práctica de seguridad en contenedores
RUN addgroup -S spring && adduser -S spring -G spring
USER spring

# Copiar únicamente el JAR final desde la etapa builder
COPY --from=builder /app/target/*.jar app.jar

# Puerto donde escucha Spring Boot
EXPOSE 8080

# Variables JVM razonables para contenedores (memoria/CPU del host)
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
