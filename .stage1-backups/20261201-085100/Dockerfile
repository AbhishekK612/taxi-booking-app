FROM tomcat:9.0-jdk11-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY taxi-booking/target/taxi-booking-1.0.1.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
