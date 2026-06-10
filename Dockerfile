# ============================================================
# ETAPA 1: BUILD - compila la aplicacion dentro de Docker
# (los alumnos no necesitan tener Maven ni Java instalados)
# ============================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Primero solo el pom: asi Docker cachea la descarga de dependencias
# y solo recompila cuando cambia el codigo
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests

# ============================================================
# ETAPA 2: RUNTIME - imagen ligera solo con Java y el JAR
# ============================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
