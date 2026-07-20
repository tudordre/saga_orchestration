FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY saga-common saga-common
COPY product-service product-service
COPY order-service order-service
COPY payment-service payment-service
COPY inventory-service inventory-service
COPY shipping-service shipping-service
COPY saga-orchestrator saga-orchestrator
COPY api-gateway api-gateway
RUN mvn -pl shipping-service -am package -DskipTests -q

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/shipping-service/target/shipping-service-*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
