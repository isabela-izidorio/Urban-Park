
# Etapa 1: Compilar o projeto Java
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests clean package


# Etapa 2: Executar a API
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/urban-park-api-1.0.0.jar app.jar

# Limitar o consumo de memória da JVM
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60.0 -XX:InitialRAMPercentage=20.0"

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "app.jar"]
