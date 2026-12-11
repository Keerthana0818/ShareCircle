#!/usr/bin/env sh
set -eu

# Disable Tomcat's TCP shutdown port (8005) and bind HTTP connector to Render's $PORT
TOMCAT_PORT="${PORT:-8080}"
sed -i 's/port="8005"/port="-1"/' /usr/local/tomcat/conf/server.xml
sed -i "s/port=\"8080\"/port=\"${TOMCAT_PORT}\"/" /usr/local/tomcat/conf/server.xml

# If no external MySQL URL is configured, start an embedded MariaDB fallback
if [ -z "${SHARECIRCLE_DB_URL:-}" ]; then
    echo "SHARECIRCLE_DB_URL not set; starting embedded MariaDB fallback..."
    mkdir -p /run/mysqld /var/lib/mysql
    chown -R mysql:mysql /run/mysqld /var/lib/mysql

    if [ ! -d /var/lib/mysql/mysql ]; then
        mariadb-install-db --user=mysql --datadir=/var/lib/mysql >/dev/null
    fi

    mariadbd --user=mysql --datadir=/var/lib/mysql --bind-address=127.0.0.1 --port=3306 --skip-name-resolve &

    i=0
    until mariadb-admin ping --socket=/run/mysqld/mysqld.sock --silent >/dev/null 2>&1; do
        i=$((i + 1))
        if [ "$i" -ge 30 ]; then
            echo "Timed out waiting for MariaDB startup."
            exit 1
        fi
        sleep 1
    done

    if ! mariadb --socket=/run/mysqld/mysqld.sock -u root -e "USE sharecircle" >/dev/null 2>&1; then
        echo "Initializing sharecircle schema and seed data..."
        mariadb --socket=/run/mysqld/mysqld.sock -u root < /app/database/01_schema.sql
        mariadb --socket=/run/mysqld/mysqld.sock -u root < /app/database/02_seed_data.sql
    fi

    # Create dedicated TCP user using password auth (avoids Debian unix_socket auth on root)
    mariadb --socket=/run/mysqld/mysqld.sock -u root <<'EOSQL'
CREATE USER IF NOT EXISTS 'sharecircle'@'127.0.0.1' IDENTIFIED BY 'sharecircle_local';
CREATE USER IF NOT EXISTS 'sharecircle'@'localhost' IDENTIFIED BY 'sharecircle_local';
CREATE USER IF NOT EXISTS 'sharecircle'@'%' IDENTIFIED BY 'sharecircle_local';
GRANT ALL PRIVILEGES ON sharecircle.* TO 'sharecircle'@'127.0.0.1';
GRANT ALL PRIVILEGES ON sharecircle.* TO 'sharecircle'@'localhost';
GRANT ALL PRIVILEGES ON sharecircle.* TO 'sharecircle'@'%';
FLUSH PRIVILEGES;
EOSQL

    export SHARECIRCLE_DB_URL="jdbc:mysql://127.0.0.1:3306/sharecircle?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8"
    export SHARECIRCLE_DB_USER="sharecircle"
    export SHARECIRCLE_DB_PASSWORD="sharecircle_local"
fi

echo "Starting Apache Tomcat on port ${TOMCAT_PORT}..."
exec catalina.sh run
