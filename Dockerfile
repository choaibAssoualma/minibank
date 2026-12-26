# Étape 1 : compiler avec Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Le pom d'abord : tant qu'il ne change pas, Docker réutilise les dépendances en cache
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# Les tests sont déjà passés avant (sur ton PC ou dans Jenkins)
RUN mvn -B package -DskipTests

# Étape 2 : image finale, avec seulement Java et le jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/minibank.jar app.jar
# Utilisateur non root
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-jar", "app.jar"]