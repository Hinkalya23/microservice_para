FROM eclipse-temurin:17-jre AS build
WORKDIR /build
COPY target/order-service-1.0.0.jar app.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/app.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
