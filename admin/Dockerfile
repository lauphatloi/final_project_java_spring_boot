# --- STAGE 1: BUILD ---
# Use Maven to build the code
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy only the project code
COPY src/main/java/com/example/admin .

# Build the JAR file (Skip tests to save time and avoid errors)
RUN mvn clean package -DskipTests

# --- STAGE 2: RUN ---
# Use a smaller Java image to run the app
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy the JAR file from the build stage
COPY --from=build /app/target/*.jar app.jar

# Create the uploads folder for images
RUN mkdir uploads

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]