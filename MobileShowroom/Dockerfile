# Stage 1: Build the Java WAR file using Maven & JDK 8
FROM maven:3.8.4-openjdk-8 as builder
WORKDIR /app
# Copy the POM to cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the actual source code and build the WAR
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Serve the pre-built WAR using Tomcat 9
FROM tomcat:9.0-jdk8-openjdk-slim
# Remove default Tomcat webapps to prevent conflicts
RUN rm -rf /usr/local/tomcat/webapps/*
# Copy the generated WAR to Tomcat's hot-deploy directory and name it ROOT.war
COPY --from=builder /app/target/MobileShowroom.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
