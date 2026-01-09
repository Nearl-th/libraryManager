FROM m.daocloud.io/docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY target/api-gateway-*.jar /tmp/
RUN set -eux; \
    JAR="$(ls /tmp/api-gateway-*.jar | grep -v plain | grep -v original | head -n 1)"; \
    cp "$JAR" /app/app.jar; \
    rm -rf /tmp/*
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]