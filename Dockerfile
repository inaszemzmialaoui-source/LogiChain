# Stage 1: Build the WAR with Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run in WildFly
FROM quay.io/wildfly/wildfly:latest

USER root
ADD https://jdbc.postgresql.org/download/postgresql-42.7.4.jar /opt/jboss/postgresql.jar
RUN chown jboss:jboss /opt/jboss/postgresql.jar

COPY --from=build /app/target/logichain.war /opt/jboss/wildfly/standalone/deployments/logichain.war
RUN chown jboss:jboss /opt/jboss/wildfly/standalone/deployments/logichain.war

COPY render-start.sh /opt/jboss/render-start.sh
RUN chmod +x /opt/jboss/render-start.sh && chown jboss:jboss /opt/jboss/render-start.sh

USER jboss
ENV JAVA_OPTS="-Xms256m -Xmx384m -Djava.net.preferIPv4Stack=true"
EXPOSE 8080

CMD ["/opt/jboss/render-start.sh"]