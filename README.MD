# Financial Tracker API

A RESTful backend application built with Spring Boot for tracking personal income and expenses. Layered architecture, JPA usage, validation, filtering, and reporting features.

---

## Features

* User management (CRUD)
* Category management
* Transaction management (income & expense)
* Filtering transactions by:
    * date range
    * type
    * category
* Financial summary report:
    * total income
    * total expenses
    * balance
    * category breakdown
* Pagination and sorting support
* Global exception handling
* DTO-based API design

---

## Tech Stack

* Java
* Spring Boot
* Spring Web
* Spring Data JPA
* Hibernate
* PostgreSQL (H2 for tests)
* Maven
* Lombok
* MapStruct
* Jakarta Validation

---

## Architecture

The project follows a layered architecture:

* Controller — REST endpoints
* Service — business logic
* Repository — database access
* DTO — request/response models
* Exception Handling — centralized error handling
* Mapper — entity ↔ DTO conversion

---

## API Overview

### Users

* `POST /users`
* `GET /users/{id}`
* `DELETE /users/{id}`
* `PUT /users/{id}`

### Categories

* `POST /categories`
* `GET /categories/{id}`
* `PUT /categories/{id}`
* `DELETE /categories/{id}`

### Transactions

* `POST /transactions`
* `GET /transactions`
* `GET /transactions/{id}`
* `PUT /transactions/{id}`
* `DELETE /transactions/{id}`

Filtering example:

```
GET /transactions?fromDate=2026-01-26T12:38:10&toDate=2026-03-28T17:31:55&userId=23&type=EXPENSE&fromAmount=500&size=5&page=0
```

### Reports

```
GET /report/summary/23?fromDate=2025-03-28T17:31:55&toDate=2026-01-26T12:38:10
```

Returns aggregated financial data for the selected period.

```
GET report/summary/categories/23?fromDate=2025-01-28T17:31:55&toDate=2027-01-28T17:31:55
```
Returns aggregated financial data with category breakdown

---

## Validation

Request validation is implemented using Jakarta Validation.
Invalid requests return structured error responses via global exception handling.

---

## Database Configuration

Configure your database in `application.yml` or `application.properties`.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## How to Run

1. Clone the repository
2. Configure database settings
3. Build the project:

```
mvn clean install
```

4. Run the application:

```
mvn spring-boot:run
```

The API will be available at:

```
http://localhost:8080
```

---

## API Testing

You can test the endpoints using Postman or any other API client.

---

### Screenshots

#### Create Transaction

![Create transaction](screenshots/create-transaction.png)

#### Get Transactions with Filters

![Create transaction with filters](screenshots/create-transaction-filters.png)

#### Financial Summary Report

![Financial summary report](screenshots/financial-summary-report.png)

---
