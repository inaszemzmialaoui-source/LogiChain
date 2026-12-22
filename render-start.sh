#!/bin/bash
set -e

JBOSS_HOME=/opt/jboss/wildfly

$JBOSS_HOME/bin/jboss-cli.sh <<EOF
embed-server --std-out=echo
module add --name=org.postgresql --resources=/opt/jboss/postgresql.jar --dependencies=jakarta.transaction.api,jakarta.persistence.api,jakarta.annotation.api
/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-xa-datasource-class-name=org.postgresql.xa.PGXADataSource)
data-source add --name=LogiChainDS --jndi-name=java:jboss/datasources/LogiChainDS --driver-name=postgresql --connection-url=${DB_URL} --user-name=${DB_USER} --password=${DB_PASS} --enabled=true
/system-property=logichain.baseUrl:add(value=${APP_BASE_URL})
stop-embedded-server
EOF

exec $JBOSS_HOME/bin/standalone.sh -b 0.0.0.0 -Djboss.http.port=${PORT:-8080}