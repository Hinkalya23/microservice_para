FROM eclipse-temurin:17-jre AS build
WORKDIR /build
COPY target/product-service-1.0.0.jar app.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/app.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
