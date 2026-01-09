FROM m.daocloud.io/docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY target/book-service-*.jar /tmp/
RUN set -eux; \
    JAR="$(ls /tmp/book-service-*.jar | grep -v plain | grep -v original | head -n 1)"; \
    cp "$JAR" /app/app.jar; \
    rm -rf /tmp/*
EXPOSE 8081
ENTRYPOINT ["java","-jar","app.jar"]