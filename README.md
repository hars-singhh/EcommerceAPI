# E-Commerce Backend API

## Overview
Pure REST API Spring Boot backend for E-Commerce platform. Removed all frontend/views. Use Postman/Frontend app to interact.

## Tech Stack
- Spring Boot 3.x (REST, Security, JPA)
- H2 Database (embedded)
- Maven
- Java 17+

## Quick Start
1. `mvn clean install`
2. `mvn spring-boot:run`
3. API base: `http://localhost:8080/api`

## Key APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List products (paginated) |
| GET | `/api/products/{id}` | Product details |
| GET | `/api/user/orders` | User orders |
| POST | `/api/user/cart` | Add to cart |
| GET | `/api/admin/products` | Admin product list |
| POST | `/api/chat/ask` | AI Chatbot |

**Auth**: Spring Security (login `/signin` → JWT planned).

## Project Structure
```
src/main/java/
├── E_Commerce_website/E_commerce/
    ├── controller/     # REST Controllers
    ├── model/          # Entities
    ├── service/        # Business Logic
    └── repository/     # JPA Repos
data/     # H2 DB files
uploads/  # User uploads
```

