# StockFlow API 📦

StockFlow is a robust, enterprise-grade RESTful API for **Inventory and Order Management** (B2B E-commerce style). It is built with **Java 21**, **Spring Boot 3.4**, and **PostgreSQL**.

This project demonstrates clean architecture, solid business logic, and backend engineering best practices. It goes beyond a simple CRUD application by implementing real-world constraints such as transactional stock deduction, order state machines, and concurrency considerations.

## 🚀 Tech Stack

*   **Language:** Java 21 (LTS)
*   **Framework:** Spring Boot 3.4.x (Web, Data JPA, Validation)
*   **Database:** PostgreSQL 16
*   **Migrations:** Flyway (Strict schema control, no `ddl-auto: update`)
*   **Mapping & Boilerplate:** MapStruct + Lombok
*   **Documentation:** OpenAPI 3.0 / Swagger UI
*   **Build Tool:** Maven

## 🏗️ Architecture & Design Decisions

The application follows a strictly layered architecture to enforce separation of concerns:
`Controller -> Service (Interface & Impl) -> Repository -> Database`

### Key Design Decisions:
1.  **DTOs over Entities:** We never expose JPA Entities directly through the API. We use MapStruct to map Entities to Request/Response DTOs at compile time. This ensures our API contracts are decoupled from our database schema.
2.  **Flyway Migrations:** Database schema is entirely managed by versioned SQL scripts. `hibernate.ddl-auto` is set to `validate` in production, ensuring predictable and repeatable deployments.
3.  **Global Exception Handling:** A `@RestControllerAdvice` intercepts all exceptions (Validations, Business Rules, Not Found) and formats them into a consistent, standard JSON response. Clients never receive raw stack traces or generic 500s for business rule violations.
4.  **Soft Deletion:** Deleting a product doesn't physically remove it from the database; it sets an `active = false` flag. This preserves historical referential integrity for past orders.

## ⚙️ Prerequisites

To run this project locally, you need:
*   [Docker](https://www.docker.com/products/docker-desktop) and Docker Compose
*   Java 21 (Optional, as the Maven Wrapper will download the required JDK or use yours)

## 🏃‍♂️ How to Run Locally

### 1. Start the Database
The project includes a `docker-compose.yml` file to quickly spin up the PostgreSQL database.

```bash
docker-compose up -d
```
*(Wait a few seconds for the database to initialize)*

### 2. Run the Application
Use the included Maven wrapper to build and start the application. You don't need Maven installed on your machine.

**On Windows:**
```cmd
.\mvnw.cmd spring-boot:run
```

**On Linux/Mac:**
```bash
./mvnw spring-boot:run
```

### 3. Explore the API Documentation
Once the application is running, open your browser and navigate to:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

From the Swagger UI, you can interact with all available endpoints, see the expected request schemas, and view response formats.

## 🛠️ Testing the Endpoints via curl

**1. Create a Category**
```bash
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics", "description":"Gadgets and devices"}'
```

**2. Create a Product**
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name":"MacBook Pro M3",
    "description":"14-inch, 16GB RAM, 512GB SSD",
    "sku":"MBP-M3-14",
    "price":1599.99,
    "stockQuantity":10,
    "categoryId":1
  }'
```

**3. List Products (Paginated)**
```bash
curl http://localhost:8080/api/v1/products?size=10&page=0
```

## 📝 Next Phases (Roadmap)
*   **Phase 2:** Spring Security, JWT Authentication, and Role-Based Access Control (Admin vs. Customer).
*   **Phase 3:** Order Management, State Machine, and transactional Stock Movement tracking.
*   **Phase 4:** Unit Tests (JUnit 5 + Mockito), Integration Tests (Testcontainers), and CI/CD Pipeline (GitHub Actions).
