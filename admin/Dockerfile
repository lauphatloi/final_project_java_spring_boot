# --- STAGE 1: BUILD ---
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# 1. Copy pom.xml and src separately (Safer than COPY . .)
COPY pom.xml .
COPY src ./src

# 2. Debug: List files to prove they exist (This will show in logs)
RUN ls -la

# 3. Build the JAR
RUN mvn clean package -DskipTests

# --- STAGE 2: RUN ---
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN mkdir uploads
ENTRYPOINT ["java", "-Dspring.data.mongodb.uri=mongodb+srv://admin:admin123@cluster0.abcde.mongodb.net/fashion_db?retryWrites=true&w=majority", "-jar", "app.jar"]
