FROM eclipse-temurin:23-jdk-alpine

WORKDIR /app

COPY target/*.jar ./app.jar

ENV JAVA_OPTS=""
ENV SPRING_CONFIG_LOCATION=classpath:/application.yml

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
