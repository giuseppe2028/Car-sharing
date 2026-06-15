# Use an official OpenJDK runtime as a parent image
FROM eclipse-temurin:21-jdk-jammy

# Copy the JAR file to the container
ADD build/libs/PaymentService-0.0.1-SNAPSHOT.jar PaymentService-0.0.1-SNAPSHOT.jar

# Run the application
ENTRYPOINT [ "java","-jar","PaymentService-0.0.1-SNAPSHOT.jar" ]