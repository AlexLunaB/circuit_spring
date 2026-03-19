FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/quarkus-app/ /app/
EXPOSE 8081
# Cambiamos el puerto por defecto de Quarkus para que no choque con Spring
ENV QUARKUS_HTTP_PORT=8081
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]