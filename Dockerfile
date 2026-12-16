FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace
COPY gradle gradle
COPY gradlew settings.gradle build.gradle ./
COPY hr-automation hr-automation
COPY hr-core hr-core
COPY hr-auth hr-auth
COPY hr-customer hr-customer
COPY hr-inquiry hr-inquiry
COPY hr-file hr-file
COPY hr-ai hr-ai
RUN chmod +x gradlew && ./gradlew :hr-automation:bootJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl git openssh-client \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --create-home --uid 10001 hr
WORKDIR /app
COPY --from=build /workspace/hr-automation/build/libs/hr-automation-0.1.0.jar /app/app.jar
RUN mkdir -p /app/files /app/projects && chown -R hr:hr /app
USER hr
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
