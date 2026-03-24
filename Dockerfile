# ============================================================
# MANJEPLUS - Dockerfile pour deploiement sur Render
# Build en 2 etapes : Maven build + Runtime JDK 17
# ============================================================

# --- Etape 1 : Build avec Maven ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Etape 2 : Runtime ---
FROM eclipse-temurin:17-jre
WORKDIR /app

# Creer les dossiers d'upload
RUN mkdir -p uploads/restaurants uploads/menu-items

# Copier le JAR depuis l'etape de build
COPY --from=build /app/target/*.jar app.jar

# Port expose (Render utilise la variable PORT)
EXPOSE 8080

# Demarrer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]
