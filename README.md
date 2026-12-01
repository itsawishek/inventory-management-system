# Inventory & Order Management System

A production-style RESTful backend application built with **Spring Boot**, **Java 21**, **Spring Security**, and **MySQL** for managing high-volume product inventory (5,000+ SKUs) and processing concurrent customer orders with transactional stock integrity.

## Tech Stack
* **Backend:** Java 21, Spring Boot 4.1.2, Spring Security, Spring Data JPA (Hibernate), Lombok
* **Database:** MySQL 8.4 (Indexed SKUs & JDBC Batch Processing)
* **Tools:** Maven, Postman, Git/GitHub, IntelliJ IDEA

## Key Features
* **High-Volume SKU Management (5,050+ SKUs):** Automated startup `DataSeeder` using Hibernate JDBC batching (`batch_size=500`) and a unique database index (`idx_product_sku`) for sub-200ms query performance.
* **Concurrency & Race-Condition Protection:** Combines `@Transactional` atomic stock deduction/restoration with JPA Optimistic Locking (`@Version`) to prevent overselling during concurrent orders.
* **Stateless API Security:** Secured all 14 REST endpoints using Spring Security (HTTP Basic Auth with BCrypt password encoding and stateless session management).
* **Global Exception Handling:** Centralized `@RestControllerAdvice` returning structured JSON error payloads for invalid requests (`400 Bad Request`) and concurrent write conflicts (`409 Conflict`).

## API Endpoints (14 Total)

All `/api/**` routes require HTTP Basic Authentication (`admin` / `admin123` by default).

### Product Endpoints (7)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/products` | Add a new product with a unique SKU |
| `GET` | `/api/products?page=0&size=20` | Retrieve paginated inventory items |
| `GET` | `/api/products/{id}` | Retrieve a product by ID |
| `GET` | `/api/products/sku/{sku}` | Fast indexed lookup by product SKU |
| `PUT` | `/api/products/{id}` | Update product details or restock quantity |
| `DELETE` | `/api/products/{id}` | Delete a product from inventory |
| `GET` | `/api/products/low-stock?threshold=10` | Filter products at or below stock threshold |

### Order Endpoints (7)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/orders` | Place an order and atomically deduct stock |
| `GET` | `/api/orders?page=0&size=20` | Retrieve paginated order history |
| `GET` | `/api/orders/{id}` | Retrieve order details by ID |
| `GET` | `/api/orders/status/{status}` | Filter orders by status (`PLACED`, `COMPLETED`, `CANCELLED`) |
| `PATCH` | `/api/orders/{id}/complete` | Mark an order as completed |
| `PATCH` | `/api/orders/{id}/cancel` | Cancel an order and atomically restore stock |
| `DELETE` | `/api/orders/{id}` | Delete an order record |

### Example Request (`POST /api/orders`)
```json
{
  "productId": 1,
  "quantity": 2
}
```

## Setup & Run
1. Create a MySQL database named `inventory_db`.
2. Set environment variables: `DB_PASSWORD` (required), plus optional `API_USER` and `API_PASSWORD` (defaults to `admin` / `admin123`).
3. Run `InventoryApplication.java` or execute `./mvnw spring-boot:run`.
4. Authenticate with Basic Auth in Postman and test endpoints on `http://localhost:8080`.