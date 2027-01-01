# Stage 1: Build and test using JDK 21
FROM maven:3-eclipse-temurin-21 AS builder
WORKDIR /app
# Copy the POM to cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the actual source code and build the WAR
COPY src ./src
RUN mvn -B clean package

# Stage 2: Serve the pre-built WAR using Tomcat 9
FROM tomcat:9.0-jdk21-temurin
# Remove default Tomcat webapps to prevent conflicts
RUN rm -rf /usr/local/tomcat/webapps/*
# Copy the generated WAR to Tomcat's hot-deploy directory and name it ROOT.war
COPY --from=builder /app/target/MobileShowroom.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
