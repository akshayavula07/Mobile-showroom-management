# Tillu Gadgets | Mobile Showroom Management

A Java MVC web application for small mobile retail showrooms. It replaces manual stock registers and invoice calculations with a centralized administrative workflow.

## Features

| Module | Functionality |
| --- | --- |
| Authentication | Administrator login with salted PBKDF2 password hashes, session rotation, inactivity timeout, CSRF-protected forms and logout. |
| Dashboard | Live stock, brand and active sales totals; model cards; available quantities and low-stock indicators. |
| Inventory | Add and edit mobiles, prices and stock; delete only products without invoices. |
| Accessories | Add compatible accessories, manage stock and select compatible items during billing. |
| Billing | Validate customer details, calculate GST and invoice totals on the server, atomically create invoices and deduct inventory. |
| Customer directory | Search customer names and contact details; accessible only after login. |
| Sales reports | Search records, revise quantities, cancel sales without destroying the invoice, restore inventory, export XLSX. |
| Invoices | Download PDF invoices, including cancelled invoices; optionally email PDFs over configured TLS SMTP outside demo mode. |

## Architecture

Browser (HTML, CSS, JavaScript and JSP) → authenticated Servlet controllers → service/DAO layer → JDBC → MySQL or local H2.

- `src/main/webapp`: JSP views, styles and packaged product images.
- `src/main/java/com/showroom/controller`: HTTP endpoints and workflows.
- `src/main/java/com/showroom/service`: transactional checkout, revision and cancellation.
- `src/main/java/com/showroom/dao`: prepared SQL statements and data access.
- `src/main/java/com/showroom/security`: authentication hashing and request guard.
- `src/main/resources`: local demo schema and fictional catalog.
- `src/test`: independent H2-backed tests.

Tables: users, mobiles, customers, accessories, bills, bill_accessories. Each sale references its customer and mobile, records its original unit price and maintains accessory purchase prices. Cancelling an active sale restores inventory and retains the record. Monetary arithmetic uses BigDecimal and the submitted client-side total is not authoritative.

## Quick start (local demo)

Requirements: JDK 17 or 21, Maven 3.9+, Apache Tomcat 9 (Servlet 4 / javax APIs). Use a supported, patched Tomcat release. Tomcat 10+ requires a Jakarta migration.

From the repository root:

```bash
cd MobileShowroom
mvn clean package
```

Copy `target/MobileShowroom.war` into the Tomcat 9 `webapps` directory. On macOS/Linux, start the server from a local terminal:

```bash
export SHOWROOM_DEMO=true
/path/to/tomcat/bin/catalina.sh run
```

On Windows PowerShell: set `$env:SHOWROOM_DEMO = "true"`, then run the Tomcat `bin\catalina.bat run` script.

Open http://localhost:8080/MobileShowroom/login.jsp.

- Demo username: `admin`
- Demo password: `DemoOnly-2027!`

The demo creates a local file-backed H2 database in the server working directory and seeds the catalog only if both catalog tables are empty. No external database account or SMTP setup is needed. Use fictional names, emails and phone numbers. Keep demo access on localhost; do not expose shared demo credentials publicly.

## MySQL configuration (new database)

Do not import the schema over a database containing existing records expecting an automatic migration. Back it up first. For a fresh MySQL database, run `database.sql` using a database administrator, then create a dedicated least-privilege runtime database user. The runtime needs SELECT, INSERT, UPDATE and DELETE on the application tables, not database-wide administrative rights.

Set environment variables before starting Tomcat:

| Variable | Purpose |
| --- | --- |
| MYSQL_URL | JDBC URL, e.g. jdbc:mysql://localhost:3306/mobile_showroom |
| MYSQL_USER | Dedicated application database user |
| MYSQL_PASSWORD | Database user password |
| SHOWROOM_ADMIN_PASSWORD | Strong initial admin password, 12–128 characters; only used if users table is empty |
| SHOWROOM_DEMO | Set true only for local demo; omit for MySQL |
| SMTP_HOST | Optional email provider's SMTP server |
| SMTP_PORT | Default 587; STARTTLS required |
| SMTP_USER | Optional SMTP sender |
| SMTP_PASS | Optional SMTP password/app password |

Use an authenticated TLS connection when the database is remote, secure the site's HTTPS and secret configuration, restrict access to authorized admins, and rotate credentials. Never commit passwords into Git. For fresh MySQL startup the initializer creates only a hashed admin when the users table is empty. Do not enable SMTP in a shared demo. Email sends only when the admin explicitly selects the checkbox and a valid email is supplied; sale creation does not depend on successful delivery.

### Existing database upgrade

This release changes legacy schema and authentication. Do not run destructive resets.
1. Create and validate a complete backup; test migration on a copy.
2. Inspect `SHOW COLUMNS` and foreign keys before applying schema changes. If absent, add nullable `customers.email VARCHAR(254)`, and align the accessory compatibility column with `compatible_model VARCHAR(100)`.
3. Add `bills.status VARCHAR(15) NOT NULL DEFAULT 'ACTIVE'` if absent, and add nullable `bills.unit_price DECIMAL(10,2)`. Reconcile original invoice prices from trustworthy historic records before making unit_price NOT NULL. Existing prices are not reliable historical prices after edits.
4. Reconcile past inventory and invoice totals; replace cascading delete constraints for invoice/customer/mobile relationships with restrictive foreign keys only after validating the migration.
5. Reset legacy plaintext admin accounts to unique PBKDF2 password hashes via an administrator-controlled migration; the new login deliberately refuses plaintext. For a fresh demo, the initializer manages the first user. For legacy accounts, use the helper `com.showroom.util.AdminPasswordTool` described below.
6. Verify billing, reporting and recovery against the staging database before switching production. No automatic destructive migration is performed.

### Legacy administrator password reset

After building, set the MySQL variables above and `SHOWROOM_ADMIN_PASSWORD` to a new strong password using your local secret manager or shell environment. Run the helper using a local Maven Java execution with the existing account's username:

```bash
mvn -q exec:java -Dexec.mainClass=com.showroom.util.AdminPasswordTool -Dexec.args=admin
```

The helper updates only the specified existing username, and never prints the password. Unset the temporary password after use. Never run it against a public demo, or against production without authorization.

## Typical demonstration
1. Sign in and inspect brand-wise inventory and dashboard metrics.
2. Add a mobile with a packaged image filename such as `logo.png`; manage accessories.
3. Create a customer sale with available mobile stock, optional compatible accessories and an applicable GST value.
4. Download the PDF, inspect the report and customer directory, export XLSX.
5. Revise a sale, then cancel it and confirm the stock is restored.
6. Logout; protected pages require authentication.

The demo GST default of 18% is illustrative; the operator must determine the legally applicable tax for a real transaction. This application is an academic management system, not a certified tax or point-of-sale system. It does not collect Aadhaar for new sales. MySQL deployment and live SMTP require separate environment-specific validation.

## Testing

```bash
mvn test
mvn package
```

Tests cover server-calculated totals and stock updates, edit/cancel stock restoration, incompatible accessories rolling back, insufficient stock, and salted password hashing. The WAR is generated at `target/MobileShowroom.war`.

An HTTP smoke test is included: with a **fresh, isolated local demo database** running on port 8080, run `python3 scripts/smoke-test.py 8080`. It creates synthetic inventory and customer records, checks authentication and CSRF, page rendering, checkout, calculated prices, PDF/XLSX exports, revision, cancellation, stock restoration, invalid ID handling, and logout. Never run against a real database or an existing demo with records.

A Dockerfile is included as an alternative packaging route. It needs the same explicit database configuration (or local-only demo mode); the container deployment has not been independently verified.

## Credits

Akshay Avula | [GitHub](https://github.com/akshayavula07) | [Portfolio](https://akshayavula07.github.io/portfolio/)
