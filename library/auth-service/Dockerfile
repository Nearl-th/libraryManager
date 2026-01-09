FROM m.daocloud.io/docker.io/library/eclipse-temurin:17-jre
WORKDIR /app

# 复制真正的 spring-boot 可执行 jar（排除 *plain.jar / original-*.jar）
COPY target/auth-service-*.jar /tmp/
RUN set -eux; \
    ls -la /tmp; \
    JAR="$(ls /tmp/auth-service-*.jar | grep -v plain | grep -v original | head -n 1)"; \
    cp "$JAR" /app/app.jar; \
    rm -rf /tmp/*

EXPOSE 8083
ENTRYPOINT ["java","-jar","app.jar"]