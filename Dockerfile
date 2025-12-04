# Use the official OpenJDK 11 image as the base image
FROM openjdk:11-jdk-slim

# Set the working directory inside the container
WORKDIR /app

# Copy the Maven build output from the target directory on the host to the container
COPY target/codebook-operator-be-0.0.1-SNAPSHOT.jar /app/codebook-operator-be-0.0.1-SNAPSHOT.jar

# Set environment variables
ENV TZ=GMT
ENV JAVA_OPTS="-Xmx512m -Xms256m"

ENV APP_PORT=8902

# Expose the application port
EXPOSE ${APP_PORT}

# Entry point to run the application, passing the port as an argument
ENTRYPOINT ["sh", "-c", "java -jar /app/codebook-operator-be-0.0.1-SNAPSHOT.jar --server.port=${APP_PORT}"]
