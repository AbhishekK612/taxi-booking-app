FROM tomcat:9.0-jdk21-temurin-noble
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && rm -rf /usr/local/tomcat/webapps/*
COPY taxi-booking/target/taxi-booking-1.0.1.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=20s --retries=12 \
  CMD curl --fail --silent http://127.0.0.1:8080/ >/dev/null || exit 1
