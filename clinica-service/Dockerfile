# Etapa 1: compilar con Maven (necesita la raíz del monorepo por el módulo common)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -q -pl clinica-service -am package -DskipTests

# Etapa 2: imagen final solo con el JRE y el jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/clinica-service/target/clinica-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
