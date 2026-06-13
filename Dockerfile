# ----- Estagio 1: Build da aplicacao -----
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia o pom primeiro para aproveitar o cache de dependencias
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copia o codigo fonte e empacota (pulando os testes no build da imagem)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ----- Estagio 2: Imagem de execucao -----
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Usuario nao-root por seguranca
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

# Copia o JAR gerado no estagio de build
COPY --from=build /app/target/api-user-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
