#!/usr/bin/env sh
set -eu

# Bind Tomcat HTTP connector to Render's $PORT (defaults to 8080)
TOMCAT_PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${TOMCAT_PORT}\"/" /usr/local/tomcat/conf/server.xml

# If no external MySQL URL is configured, start an embedded MariaDB fallback
if [ -z "${SHARECIRCLE_DB_URL:-}" ]; then
    echo "SHARECIRCLE_DB_URL not set; starting embedded MariaDB fallback..."
    mkdir -p /run/mysqld /var/lib/mysql
    chown -R mysql:mysql /run/mysqld /var/lib/mysql

    if [ ! -d /var/lib/mysql/mysql ]; then
        mariadb-install-db --user=mysql --datadir=/var/lib/mysql >/dev/null
    fi

    mariadbd --user=mysql --datadir=/var/lib/mysql --bind-address=127.0.0.1 --port=3306 &

    i=0
    until mariadb-admin ping --host=127.0.0.1 --silent >/dev/null 2>&1 || mariadb-admin ping --silent >/dev/null 2>&1; do
        i=$((i + 1))
        if [ "$i" -ge 30 ]; then
            echo "Timed out waiting for MariaDB startup."
            exit 1
        fi
        sleep 1
    done

    # Enable TCP passwordless root access for local container JDBC
    mariadb -u root <<'EOSQL'
CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED BY '';
GRANT ALL PRIVILEGES ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION;
FLUSH PRIVILEGES;
EOSQL

    if ! mariadb -u root -e "USE sharecircle" >/dev/null 2>&1; then
        echo "Initializing sharecircle schema and seed data..."
        mariadb -u root < /app/database/01_schema.sql
        mariadb -u root < /app/database/02_seed_data.sql
    fi

    export SHARECIRCLE_DB_URL="jdbc:mysql://127.0.0.1:3306/sharecircle?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8"
    export SHARECIRCLE_DB_USER="root"
    export SHARECIRCLE_DB_PASSWORD=""
fi

exec catalina.sh run
