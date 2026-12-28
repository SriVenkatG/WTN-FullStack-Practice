#!/usr/bin/env bash
# Sourced by the official MySQL container after the application schemas are created.
for schema in auth passenger bus route booking payment notification; do
  mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "GRANT ALL PRIVILEGES ON wayline_${schema}.* TO 'wayline'@'%';"
done
