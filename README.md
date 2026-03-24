# Account Service
REST API for managing customer accounts with deposits, withdrawals, and transaction history.

# The Stack
Backend:
- Java 17, Spring Boot 3.2.0, Spring Data JPA
- PostgreSQL / H2 (testing)
- Flyway (db migrations)
- Maven

Frontend:
- Vue.js 3
- runs directly in browser via CDN

# Setup
# 1. Create Database
createdb accountdb

Or using the psql:

- psql -U postgres
- CREATE DATABASE accountdb;

# 2. Build and Run Backend
- cd account-service
- mvn clean install
- mvn spring-boot:run

API runs at address: `http://localhost:8080/api`

# 3. Access Frontend
Open browser: `http://localhost:8080/api/`

Register a new account and log into to test the application.

# Configuration
All settings are in Java config classes (`src/main/java/com/accountservice/config/`). 

Database defaults:
- Host: `localhost:5432`
- Database: `accountdb`
- User: `postgres`
- Password: `postgres`

To change, edit `DataSourceConfig.java`.

# String Storage
All validation messages and error strings are stored in: `src/main/resources/constants.properties`.
They are auto generated into `AppConstants.java` during mvn build.

# API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/accounts` | Create account |
| GET | `/accounts/{id}` | Get account details |
| POST | `/accounts/{id}/deposit` | Deposit funds |
| POST | `/accounts/{id}/withdraw` | Withdraw funds |
| GET | `/accounts/{id}/history` | Get transaction history | 

# Testing
mvn test or mvn clean install - run the tests automatically
