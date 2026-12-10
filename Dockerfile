
# Etapa 1: construir a aplicação
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copiar os ficheiros de configuração e o código-fonte
COPY . .

# Compilar e gerar o JAR
RUN chmod +x mvnw && ./mvnw clean package -DskipTests

# Etapa 2: executar a aplicação
FROM eclipse-temurin:21-jre

WORKDIR /app

# Criar utilizador sem privilégios administrativos
RUN useradd --system --uid 10001 appuser

# Copiar o JAR produzido na etapa de construção
COPY --from=build /app/target/*.jar app.jar

# Executar como utilizador não privilegiado
USER 10001

# Porta utilizada pela API
EXPOSE 8080

# Iniciar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
