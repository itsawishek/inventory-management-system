# Inventory & Order Management System

A RESTful backend application built with **Spring Boot**, **Java 21**, and **MySQL** for managing product inventory and processing customer orders with automatic transactional stock deduction.

## Tech Stack
* **Backend:** Java 21, Spring Boot 4.1.2, Spring Data JPA, Lombok
* **Database:** MySQL 8.4
* **Tools:** Maven, Postman, IntelliJ IDEA

## Key Features
* **Product Management:** Add new products with unique SKUs and retrieve all inventory items.
* **Transactional Order Processing:** Automatically validates available stock, deducts ordered quantities, calculates total prices, and rolls back changes on failure using `@Transactional`.
* **Global Exception Handling:** Returns clean, structured `400 Bad Request` JSON responses for invalid requests (e.g., insufficient stock or missing product IDs) via `@RestControllerAdvice`.

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/products` | Add a new product to inventory |
| `GET` | `/api/products` | Retrieve all products |
| `POST` | `/api/orders` | Place an order and automatically deduct stock |
| `GET` | `/api/orders` | Retrieve all placed orders |

### Example Request (`POST /api/orders`)
```json
{
  "productId": 1,
  "quantity": 2
}
```

### Example Error Response (`400 Bad Request`)
```json
{
  "error": "Not enough stock! Available: 13",
  "timestamp": "2026-12-01T18:55:58.706736",
  "status": 400
}
```

## Setup & Run
1. Create a MySQL database named `inventory_db`.
2. Set your MySQL password as an environment variable named `DB_PASSWORD`.
3. Run `InventoryApplication.java` or execute `./mvnw spring-boot:run`.
4. Test the endpoints on `http://localhost:8080`.