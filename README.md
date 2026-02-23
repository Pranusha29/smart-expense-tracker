# Smart Expense Tracking System

A full-stack expense tracking application built with **Java Spring Boot**, **MySQL**, and **Thymeleaf**. Implements MVC architecture with Spring Data JPA.

## Features

- **User Authentication** – Register, login, logout with Spring Security
- **Expense CRUD** – Create, read, update, delete expenses
- **Category Management** – Organize expenses by categories with optional budget limits
- **Reports** – View total spending and breakdown by category for custom date ranges
- **Dashboard** – Overview of monthly spending and category-wise summary

## Tech Stack

| Layer    | Technology       |
|----------|------------------|
| Backend  | Spring Boot 3.2  |
| Security | Spring Security 6|
| ORM      | Spring Data JPA  |
| Database | MySQL            |
| View     | Thymeleaf        |
| Build    | Maven            |

## Project Structure

```
src/main/java/com/expensetracker/
├── config/           # SecurityConfig, WebMvcConfig
├── controller/       # Auth, Dashboard, Expense, Category, Report
├── entity/           # User, Category, Expense
├── repository/       # JPA repositories
├── security/         # CustomUserDetailsService
├── service/          # Business logic
└── ExpenseTrackerApplication.java

src/main/resources/
├── application.properties      # Main config
├── application-dev.properties  # H2 for development
└── templates/                  # Thymeleaf views
    ├── auth/       # login, register
    ├── expenses/   # list, form
    ├── categories/ # list, form
    ├── reports/    # index
    ├── fragments.html
    ├── index.html
    └── dashboard.html
```

## Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **MySQL 8** (or use H2 with dev profile)

## Setup

### 1. Database

Create a MySQL database and user (optional, DB is auto-created if allowed):

```sql
CREATE DATABASE expense_tracker;
-- Update username/password in application.properties
```

### 2. Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run with H2 (Development)

No MySQL needed – use in-memory H2:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

H2 console: `http://localhost:8080/h2-console`

### 4. Run with MySQL

```bash
mvn spring-boot:run
```

### 5. Access the App

- Home: http://localhost:8080
- Register a user, then log in
- Add categories, then add expenses
- View reports and dashboard

## API Overview

| URL            | Method | Description           |
|----------------|--------|-----------------------|
| /              | GET    | Landing page          |
| /login         | GET/POST | Login               |
| /register      | GET/POST | Register            |
| /dashboard     | GET    | Dashboard (auth)      |
| /expenses      | GET    | List expenses         |
| /expenses/new  | GET/POST | Create expense      |
| /expenses/{id}/edit | GET/POST | Edit expense    |
| /categories    | GET    | List categories       |
| /categories/new| GET/POST | Create category     |
| /reports       | GET    | Reports (date range)  |

## License

MIT
