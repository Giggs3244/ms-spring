# Stage 1: build
FROM maven:3.10.2-eclipse-temurin-25-alpine AS builder
WORKDIR /app
COPY . .
# El primer punto representa el pc y el segundo punto representa el contenedor, copiar desde ... hacia
RUN mvn clean package -DskipTests
# RUN instruccion ejecutada en tiempo de construccion de la imagen

# Stage 2: Runtime
FROM eclipse-temurin:25.0.5.1_2-jre-alpine-3.24
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
# --from=builder (hacemos referencia al stage 1: build, la siguiente ruta corresponde a la ruta de la imagen del stage 1: build (NO es la ruta del host))
ENTRYPOINT ["java", "-jar", "app.jar"]
# ENTRYPOINT instruccion ejecutada en tiempo de ejecucion, cuando se ejecuta un contenedor (por ejemplo, docker run)