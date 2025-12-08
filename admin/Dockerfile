# --- STAGE 1: BUILD ---
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy configuration and source code
COPY pom.xml .
COPY src ./src

# Build the JAR
RUN mvn clean package -DskipTests

# --- STAGE 2: RUN ---
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy the built JAR
COPY --from=build /app/target/*.jar app.jar

# Create uploads folder
RUN mkdir uploads

ENV MONGODB_URI="mongodb+srv://admin:admin123@fashiondb.8qqyg7i.mongodb.net/fashion_db?appName=fashionDB"
ENTRYPOINT ["java", "-jar", "app.jar"]
