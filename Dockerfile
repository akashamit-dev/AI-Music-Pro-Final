# Stage 1: Build the application using Maven
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Run the application using Tomcat
FROM tomcat:10.1-jdk17-openjdk-slim

# Purane default apps hatao taaki tumhara app main domain par chale
RUN rm -rf /usr/local/tomcat/webapps/ROOT

# Build stage se .war file ko copy karo
COPY --from=build /target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]