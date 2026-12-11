FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY services/user-service/pom.xml services/user-service/pom.xml
RUN mvn -f services/user-service/pom.xml -B dependency:go-offline
COPY services/user-service/src services/user-service/src
RUN mvn -f services/user-service/pom.xml -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/services/user-service/target/user-service-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
