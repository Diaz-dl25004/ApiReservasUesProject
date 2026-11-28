
# ============================
# Etapa 1: Build
# ============================
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copiamos primero el pom para aprovechar la cache de Docker
COPY pom.xml .

# Descargamos las dependencias
RUN mvn dependency:go-offline

# Ahora copiamos el código fuente
COPY src ./src

# Construimos el JAR
RUN mvn clean package -DskipTests


# ============================
# Etapa 2: Runtime
# ============================
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copiamos únicamente el JAR generado
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]