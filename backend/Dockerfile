# Etapa 1: compilar con Maven y JDK 17.
# Se usa la imagen de Maven en lugar de mvnw (mvnw no tiene permiso de ejecución en git).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Las pruebas no corren aquí: las *IT necesitan Docker (Testcontainers). Se ejecutan con ./mvnw verify.
RUN mvn -B -q -DskipTests package \
    && cp target/*.jar app.jar

# Etapa 2: ejecutar con un JRE 17.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 1001 app
COPY --from=build /build/app.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
