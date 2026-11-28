
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/gestion-taches.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-Xms64m", "-Xmx256m", "-jar", "app.jar"]

