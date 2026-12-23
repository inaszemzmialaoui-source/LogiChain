
#!/bin/bash
set -euo pipefail

JBOSS_HOME=/opt/jboss/wildfly

echo "===================================="
echo "Starting LogiChain configuration"
echo "===================================="

# Vérifier les variables obligatoires
: "${DB_URL:?Missing DB_URL}"
: "${DB_USER:?Missing DB_USER}"
: "${DB_PASS:?Missing DB_PASS}"

# Ajouter SSL pour Neon si nécessaire
if [[ "$DB_URL" != *"sslmode="* ]]; then
    if [[ "$DB_URL" == *"?"* ]]; then
        DB_URL="${DB_URL}&sslmode=require"
    else
        DB_URL="${DB_URL}?sslmode=require"
    fi
fi

# Vérifier le driver PostgreSQL
if [ ! -f /opt/jboss/postgresql.jar ]; then
    echo "ERROR: PostgreSQL JDBC driver not found"
    exit 1
fi

# Installer le module PostgreSQL si nécessaire
if [ ! -f "$JBOSS_HOME/modules/org/postgresql/main/module.xml" ]; then
    echo "Installing PostgreSQL JDBC module..."

    "$JBOSS_HOME/bin/jboss-cli.sh" \
      --command="module add --name=org.postgresql --resources=/opt/jboss/postgresql.jar --dependencies=java.se,jakarta.transaction.api"
fi

# Préparer la commande APP_BASE_URL côté Bash
BASE_URL_COMMAND=""

if [[ -n "${APP_BASE_URL:-}" ]]; then
    BASE_URL_COMMAND="/system-property=logichain.baseUrl:add(value=\"${APP_BASE_URL}\")"
fi

echo "Configuring PostgreSQL datasource..."

"$JBOSS_HOME/bin/jboss-cli.sh" <<EOF
embed-server --std-out=echo

if (outcome == success) of /subsystem=datasources/data-source=LogiChainDS:read-resource
    /subsystem=datasources/data-source=LogiChainDS:remove
end-if

if (outcome == success) of /subsystem=datasources/jdbc-driver=postgresql:read-resource
    /subsystem=datasources/jdbc-driver=postgresql:remove
end-if

/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver,driver-xa-datasource-class-name=org.postgresql.xa.PGXADataSource)

data-source add --name=LogiChainDS --jndi-name=java:jboss/datasources/LogiChainDS --driver-name=postgresql --connection-url="${DB_URL}" --user-name="${DB_USER}" --password="${DB_PASS}" --enabled=true

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=check-valid-connection-sql,value="SELECT 1")

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=validate-on-match,value=true)

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=background-validation,value=false)

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=idle-timeout-minutes,value=2)

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=min-pool-size,value=0)

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=max-pool-size,value=10)

/subsystem=datasources/data-source=LogiChainDS:write-attribute(name=flush-strategy,value=FailingConnectionOnly)

if (outcome == success) of /system-property=logichain.baseUrl:read-resource
    /system-property=logichain.baseUrl:remove
end-if

${BASE_URL_COMMAND}

stop-embedded-server
EOF

echo "Datasource configuration completed."

echo "Starting WildFly..."

exec "$JBOSS_HOME/bin/standalone.sh" \
    -b 0.0.0.0 \
    -Djboss.http.port="${PORT:-8080}"
