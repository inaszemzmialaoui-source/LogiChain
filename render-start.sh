
#!/bin/bash
set -euo pipefail

JBOSS_HOME=/opt/jboss/wildfly

echo "===================================="
echo "Starting LogiChain configuration"
echo "===================================="

# Check required environment variables
: "${DB_URL:?Missing DB_URL}"
: "${DB_USER:?Missing DB_USER}"
: "${DB_PASS:?Missing DB_PASS}"

# Add SSL for Neon if not already present
if [[ "$DB_URL" != *"sslmode="* ]]; then
    if [[ "$DB_URL" == *"?"* ]]; then
        DB_URL="${DB_URL}&sslmode=require"
    else
        DB_URL="${DB_URL}?sslmode=require"
    fi
fi

# Verify PostgreSQL driver
if [ ! -f /opt/jboss/postgresql.jar ]; then
    echo "ERROR: PostgreSQL JDBC driver not found"
    exit 1
fi

# Install PostgreSQL module
if [ ! -d "$JBOSS_HOME/modules/org/postgresql/main" ]; then

    echo "Installing PostgreSQL JDBC module..."

    "$JBOSS_HOME/bin/jboss-cli.sh" \
      --command="module add --name=org.postgresql --resources=/opt/jboss/postgresql.jar --dependencies=java.se,jakarta.transaction.api"
fi

# Configure WildFly
echo "Configuring PostgreSQL datasource..."

"$JBOSS_HOME/bin/jboss-cli.sh" <<EOF
embed-server --std-out=echo

if (outcome == success) of /subsystem=datasources/jdbc-driver=postgresql:read-resource
    /subsystem=datasources/jdbc-driver=postgresql:remove
end-if

/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver,driver-xa-datasource-class-name=org.postgresql.xa.PGXADataSource)

if (outcome == success) of /subsystem=datasources/data-source=LogiChainDS:read-resource
    /subsystem=datasources/data-source=LogiChainDS:remove
end-if

data-source add --name=LogiChainDS --jndi-name=java:jboss/datasources/LogiChainDS --driver-name=postgresql --connection-url="${DB_URL}" --user-name="${DB_USER}" --password="${DB_PASS}" --enabled=true

if (outcome == success) of /system-property=logichain.baseUrl:read-resource
    /system-property=logichain.baseUrl:remove
end-if

if [ -n "${APP_BASE_URL:-}" ]; then
    /system-property=logichain.baseUrl:add(value="${APP_BASE_URL}")
end-if

stop-embedded-server
EOF

echo "Datasource configuration completed."

# Start WildFly
echo "Starting WildFly..."

exec "$JBOSS_HOME/bin/standalone.sh" \
    -b 0.0.0.0 \
    -Djboss.http.port="${PORT:-8080}"
