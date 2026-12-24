#!/bin/bash
set -eu

for password in "$AUTH_DB_PASSWORD" "$PRODUCT_DB_PASSWORD" "$ORDER_DB_PASSWORD" "$PAYMENT_DB_PASSWORD"; do
    if [[ ! "$password" =~ ^[A-Za-z0-9]+$ ]]; then
        echo "Database passwords must be alphanumeric."
        exit 1
    fi
done

MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot <<SQL
CREATE DATABASE IF NOT EXISTS nexora_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS nexora_product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS nexora_order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS nexora_payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'nexora_auth_user'@'%' IDENTIFIED BY '${AUTH_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'nexora_product_user'@'%' IDENTIFIED BY '${PRODUCT_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'nexora_order_user'@'%' IDENTIFIED BY '${ORDER_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'nexora_payment_user'@'%' IDENTIFIED BY '${PAYMENT_DB_PASSWORD}';

GRANT ALL PRIVILEGES ON nexora_auth_db.* TO 'nexora_auth_user'@'%';
GRANT ALL PRIVILEGES ON nexora_product_db.* TO 'nexora_product_user'@'%';
GRANT ALL PRIVILEGES ON nexora_order_db.* TO 'nexora_order_user'@'%';
GRANT ALL PRIVILEGES ON nexora_payment_db.* TO 'nexora_payment_user'@'%';

FLUSH PRIVILEGES;
SQL
