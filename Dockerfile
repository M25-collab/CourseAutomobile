FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

COPY src/ ./src/

RUN mkdir -p bin && javac -d bin src/*.java

CMD ["java", "-cp", "bin", "Main", "auto"]
