# POS

## Dependencies

The NetBeans project uses local jars under `lib/`. Download the pinned versions and verify their
checksums before building:

```bash
mkdir -p lib
curl -fLo lib/mysql-connector-j-9.7.0.jar \
  https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar
curl -fLo lib/fontawesomefx-8.2.jar \
  https://repo1.maven.org/maven2/de/jensd/fontawesomefx/8.2/fontawesomefx-8.2.jar
printf '%s  %s\n' \
  '0353648eaa1c91e0f4020c959abf756bc866ffd583df22ae6b6f6e0cbd43eb44' \
  'lib/mysql-connector-j-9.7.0.jar' \
  '874d180c55d7a3bd5d91b867faf46b163393d57a82933707ae0737505015b69a' \
  'lib/fontawesomefx-8.2.jar' | sha256sum --check
```

Connector/J 9.0.0 must not be used; it is affected by CVE-2025-30706.

## Secure database configuration

The application reads its database connection settings from the environment and refuses to
connect as MySQL `root`:

```bash
export POS_DB_URL='jdbc:mysql://localhost:3306/pos'
export POS_DB_USER='pos_app'
export POS_DB_PASSWORD='<secret>'
```

Use a dedicated account with only the permissions the application needs. For the currently
implemented workflows, an administrator can provision one with:

```sql
CREATE USER 'pos_app'@'localhost' IDENTIFIED BY '<strong-random-password>';
GRANT SELECT ON pos.* TO 'pos_app'@'localhost';
GRANT INSERT ON pos.sales TO 'pos_app'@'localhost';
GRANT INSERT ON pos.sale_detail TO 'pos_app'@'localhost';
GRANT UPDATE (stock_qty) ON pos.products TO 'pos_app'@'localhost';
GRANT UPDATE (password) ON pos.users TO 'pos_app'@'localhost';
```

The `users.password` column must be at least `VARCHAR(128)`. Existing plaintext passwords are
replaced with PBKDF2-HMAC-SHA256 hashes after the user's next successful login. New account and
password-reset workflows must store `PasswordHasher.hash(password)` and must never store plaintext.
