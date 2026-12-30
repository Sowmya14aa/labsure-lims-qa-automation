# Database Setup Guide — LabSure LIMS (MySQL 8)

## Prerequisites
- MySQL Server **8.0+** (or Docker Desktop running `docker-compose.yml`).
- Optional: MySQL Workbench or `mysql` CLI.

## 1. Create Database and Application User

Connect as MySQL `root` (replace the password with your own strong secret):

```sql
CREATE DATABASE IF NOT EXISTS labsure_lims
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'labsure_user'@'localhost' IDENTIFIED BY 'YOUR_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON labsure_lims.* TO 'labsure_user'@'localhost';
FLUSH PRIVILEGES;
```

## 2. Run Schema and Seed Scripts

```bash
mysql -u labsure_user -p labsure_lims < database/schema.sql
mysql -u labsure_user -p labsure_lims < database/seed.sql
```

> **Note:** When the Spring Boot backend starts with `LABSURE_SEED_ENABLED=true`, its idempotent `DataSeeder` automatically creates demo users (with BCrypt-hashed passwords from environment variables), laboratories, test categories, parameters, sample records spanning every lifecycle stage, assignments, test results, approvals, generated reports, and audit logs.

## 3. Run SQL Validation Suite

```bash
mysql -u labsure_user -p labsure_lims < database/validation_queries.sql
```

All integrity checks (Q02, Q03, Q10, Q11, Q12, Q15, Q16, Q18) should return **0 violation rows** (or count `0`).

## 4. Zero-Setup Local Mode (H2 MySQL Compatibility)

If MySQL 8 is not running locally, the backend supports an isolated H2 MySQL-compatibility profile for rapid demos and automated unit testing:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

All production deployments, Docker Compose environments, and GitHub Actions CI pipelines run against real **MySQL 8.0**.
