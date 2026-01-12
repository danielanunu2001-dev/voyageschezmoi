# Builder stage
FROM maven:3.10.1-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml mvnw .mvn/ .
COPY src ./src
RUN mvn -B -DskipTests=false clean package

# Runtime stage
FROM eclipse-temurin:21-jre-jammy
ARG JAR_FILE=target/*.war
COPY --from=build /workspace/${JAR_FILE} /app/app.war
EXPOSE 8080
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app/app.war"]
