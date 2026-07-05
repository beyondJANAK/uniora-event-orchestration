FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY shared-library/pom.xml ./shared-library/pom.xml
COPY shared-library/src ./shared-library/src
RUN mvn -f shared-library/pom.xml clean install -DskipTests
COPY object-storage-service/pom.xml .
RUN mvn dependency:go-offline -B
COPY object-storage-service/src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
