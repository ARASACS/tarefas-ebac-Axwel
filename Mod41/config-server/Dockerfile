FROM eclipse-temurin:11-jre
LABEL maintainer="Axwel"
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
