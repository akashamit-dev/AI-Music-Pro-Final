# Stage 1: Build the application using Maven and JDK 24
# Humne yahan 'openjdk-24' wala image use kiya hai
FROM maven:3.9.9-eclipse-temurin-24 AS build
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Run the application using Tomcat
# Tomcat 10.1 ke saath JDK 24 runtime
FROM tomcat:10.1-jdk24-openjdk-slim

# Default apps hatao taaki aapka app main domain par chale
RUN rm -rf /usr/local/tomcat/webapps/ROOT

# Build stage se .war file copy karo
COPY --from=build /target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]