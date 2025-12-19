FROM gradle:9.1.0-jdk21

ENV GRADLE_USER_HOME=/home/gradle/cache
WORKDIR /app/bank-rest-main
COPY src ./src
COPY build.gradle settings.gradle ./

RUN gradle clean bootJar -i --stacktrace

EXPOSE 8999
ENTRYPOINT ["java", "-jar", "/app/bank-rest-main/build/libs/bank_rest-main-0.0.1-SNAPSHOT.jar"]

