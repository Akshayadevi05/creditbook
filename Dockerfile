
# Step 1: Build the jar
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -q -B -DskipTests package

# Step 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV JAVA_TOOL_OPTIONS="-Xmx380m -Duser.timezone=Asia/Kolkata"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
