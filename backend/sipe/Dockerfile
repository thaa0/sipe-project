# Build
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY src/ src/
RUN ./mvnw -q -B -DskipTests package && cp target/sipe-*.jar app.jar

# Execução
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd --system sipe && useradd --system --gid sipe sipe
COPY --from=build /app/app.jar app.jar
USER sipe
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
