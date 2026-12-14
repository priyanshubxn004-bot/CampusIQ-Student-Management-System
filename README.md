# CampusIQ — Smart Student Management System

CampusIQ is a Java + JDBC + MySQL academic operations web application. It combines student records, attendance, assessment results, academic risk signals and an audit trail in one dashboard.

## Highlights
- Java 17, Spring Boot, JDBC and MySQL
- Student CRUD with server-side validation and duplicate protection
- Searchable student directory and CSV export
- Attendance register with one record per student/course/date
- Assessment result entry with marks validation
- Attendance watchlist (below 75%) and performance overview
- BCrypt password hashing, session-based login and logout
- Audit log for student create/update/delete operations
- Responsive dashboard UI

## Requirements
- JDK 17+
- Maven 3.9+
- MySQL 8+

## Run locally

1. Create a database user in MySQL, or use your local development credentials.
2. Open a terminal in this project directory.
3. Set database environment variables if your local setup differs from the defaults:

   **Windows PowerShell**
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/campusiq?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USER="root"
   $env:DB_PASSWORD="your_mysql_password"
   $env:ADMIN_USER="admin"
   $env:ADMIN_PASSWORD="Choose-A-Strong-Password!"
   ```

   **macOS/Linux**
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/campusiq?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USER="root"
   export DB_PASSWORD="your_mysql_password"
   export ADMIN_USER="admin"
   export ADMIN_PASSWORD="Choose-A-Strong-Password!"
   ```

4. Start the application:
   ```bash
   mvn spring-boot:run
   ```
5. Open http://localhost:8080 and sign in with the `ADMIN_USER` and `ADMIN_PASSWORD` values you configured.

If no admin account exists, the application creates the first one on startup. For local evaluation only, defaults are `admin` / `ChangeMe123!`. Change these immediately and never deploy with defaults.

## Database
`schema.sql` creates the tables and inserts sample course catalog entries. The database is created automatically when the configured MySQL user has permission to create databases. Otherwise create `campusiq` manually first.

## Suggested demo flow
1. Add 3–5 students with unique roll numbers and email addresses.
2. Open Academics and mark attendance on multiple dates.
3. Add results for at least two assessments.
4. Open Insights & audit to view attendance risk and activity history.
5. Export the student directory as CSV.

## Project structure
```text
src/main/java/in/campusiq/
  config/       App configuration and first-admin bootstrap
  model/        Student record
  repo/         JDBC repository
  service/      Audit service
  web/          MVC controllers and authentication interceptor
src/main/resources/
  schema.sql
  templates/    Thymeleaf pages
  static/css/   Responsive interface
```

## Important engineering notes
This is a portfolio/demo project, not a production-ready university ERP. Before production use, add CSRF protection, stronger role-based authorization, password reset and account lockout, pagination, centralized exception handling, integration tests, secrets management, backups and HTTPS. The current app has an `ADMIN` role field but does not yet implement separate faculty permissions. Do not claim those controls as completed until implemented and tested.

## Resume-safe project description
**CampusIQ — Student Management System | Java, Spring Boot, JDBC, MySQL**
- Built a web-based student information system with CRUD workflows, searchable records and CSV export using Java, JDBC and MySQL.
- Implemented session-based authentication with BCrypt password hashing, server-side input validation and duplicate-record handling.
- Developed attendance and assessment modules with automated attendance-risk indicators and academic performance summaries.
- Added audit logging to track student-record changes and improve operational traceability.
