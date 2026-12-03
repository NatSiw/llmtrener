FROM eclipse-temurin:21-jdk
WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

RUN --mount=type=cache,target=/root/.m2 ./mvnw clean package -DskipTests
ENV TZ=Europe/Warsaw
CMD ["java", "-jar", "target/llmtrener-0.0.1-SNAPSHOT.jar"]