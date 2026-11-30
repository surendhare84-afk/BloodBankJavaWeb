# LifeLine – Java Blood Bank Web Application

A responsive browser-based Blood Bank Management System. The application UI and business logic are written in Java using Vaadin + Spring Boot. PostgreSQL stores donors, patients, stock and request history.

## Features
- Public home page and blood stock view
- Public donor registration (donated units update stock)
- Public blood request submission
- Admin login and dashboard
- Admin donor/patient lists and request approval/rejection
- Stock decreases only when a pending request is approved and enough stock exists
- PostgreSQL persistence; records remain after application restarts when connected to a persistent PostgreSQL database

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Run locally
1. Create a database named `bloodbank`.
2. Set environment variables if your PostgreSQL credentials differ:
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `DATABASE_URL=jdbc:postgresql://localhost:5432/bloodbank`
3. Set `ADMIN_USERNAME` and a strong `ADMIN_PASSWORD`.
4. Run: `mvn spring-boot:run`
5. Open `http://localhost:8080`.

Default local admin is `admin` / `ChangeMe123!`. Change it before exposing the app publicly.

## Free deployment outline (Render + external PostgreSQL)
1. Push this folder to a GitHub repository.
2. Create a PostgreSQL database with a provider that offers persistent storage and a free tier (check its current limits/expiry before use).
3. In Render, create a new Web Service from the GitHub repo and select Docker.
4. Add environment variables:
   - `DATABASE_URL`: JDBC URL, e.g. `jdbc:postgresql://HOST:5432/DBNAME?sslmode=require`
   - `DB_USERNAME`: database username
   - `DB_PASSWORD`: database password
   - `ADMIN_USERNAME`: your chosen admin username
   - `ADMIN_PASSWORD`: a long unique password
5. Deploy. Render supplies the public URL.

Important: a free web-service instance may sleep or be suspended under provider policy. Free database plans can have quotas, expiry, or deletion policies. For permanent retention, use a PostgreSQL plan with persistent storage and backups; a free tier is not a guarantee of indefinite storage. Keep database credentials secret and never commit them to GitHub.

## Java-only clarification
All application screens and UI event handling are written in Java (Vaadin). A web browser still uses its built-in web rendering engine; this project does not require you to write separate HTML, CSS or JavaScript files.
