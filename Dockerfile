FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/*.jar smsmaketadaptor.jar


EXPOSE 9101

ENTRYPOINT ["java","-jar","smsmaketadaptor.jar"]