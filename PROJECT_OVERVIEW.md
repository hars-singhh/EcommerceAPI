# E-Commerce Backend API - Full Project Overview

## 🎯 Architecture
**Monolithic Spring Boot REST API** (3-tier: Controller → Service → Repository).
- **Controllers**: `/api/*` endpoints (JSON only, no views).
- **Services**: Business logic, validation, email utils.
- **Models/Entities**: JPA @Entity (Product, UserDtls, Category, Order, etc.).
- **Repos**: Spring Data JPA.
- **Security**: Spring Security (form login → API tokens).
- **DB**: H2 embedded (data/codehunt.*.db).
- **Uploads**: `/uploads/reviews/` for images/media.

**Flow**: User auth → Cart/Order → Payment sim → Admin manage → AI Chat.

## 📁 Structure
```
.
├── pom.xml (Maven deps)
├── src/main/java/E_Commerce_website/E_commerce/
│   ├── controller/
│   │   ├── UserController.java (/api/user/* - cart/orders/profile)
│   │   ├── HomeController.java (/api/products, /api/product/{id})
│   │   ├── AdminController.java (/api/admin/* - CRUD)
│   │   ├── ForgotPasswordController.java (/api/auth/reset)
│   │   └── Aichatbot/ChatController.java (/api/chat/ask)
│   ├── model/ (Product, Category, UserDtls, ProductOrder/Cart/Review)
│   ├── service/ (ProductService, UserService, OrderService, ReviewService, ChatService)
│   ├── repository/
│   └── config/ (Security, Email)
├── data/ (H2 DB)
├── uploads/reviews/ (media)
└── target/ (build)
```

## 🗄️ Database Schema (H2)
Tables (inferred):
- `user_dtls` (id, name, email, password, role=USER/ADMIN)
- `category` (id, name, parent, active)
- `product` (id, title, price, stock, image, category)
- `cart` (user_id, product_id, qty)
- `product_order` (order_id, user_id, product, status, total_price)
- `review` (id, product_id, user_id, rating, comment, media[])
- `contact_message`, `password_reset_token`

**Status enum**: PENDING → SHIPPED → DELIVERED → CANCELLED | RETURN/REPLACE requests.

## 🔌 API Endpoints (Postman-ready)
### Public
| Method | Path | Desc |
|--------|------|------|
| GET | `/api/products?pageNo=0&pageSize=12` | Paginated products (?categoryId=1&ch=phone) |
| GET | `/api/products/{id}` | Product + reviews/similar |
| POST | `/api/chat/ask` | `{question: \"?\"}` → AI answer |

### Auth (/signin)
- POST register: Multipart user+img
- POST login: Form email/pass

### User (/api/user/) - Principal req
| GET | `/api/user/cart` | Cart items |
| POST | `/api/user/save-order` | OrderRequest → success |
| GET | `/api/user/user-orders` | My orders |
| POST | `/api/user/return-replace/request` | `{orderId, type, reason}` |

### Admin (/api/admin/)
| GET | `/api/admin/products` | All products paginated |
| POST | `/api/admin/saveProduct` | Multipart product |
| GET | `/api/admin/orders` | Orders paginated |
| POST | `/api/admin/update-order-status` | id+st |

## 🚀 Run & Test
```
mvn clean spring-boot:run
# H2 Console: http://localhost:8080/h2-console (jdbc:h2:file:./data/codehunt)
```
**Test**: curl -X GET http://localhost:8080/api/products

## 🔧 Deployment
Dockerize → Railway/Vercel → RDS Postgres.
Add JWT for stateless API.

## 📈 Features
1. **Catalog**: Hierarchical cats/products, search/paginate.
2. **Cart/Order**: Add/remove, stock check, status workflow.
3. **Auth**: Register/login/reset (Brevo email).
4. **Reviews**: Rating+media, delete own.
5. **Admin**: CRUD products/users/orders.
6. **Chatbot**: AI Q&A.
7. **Contact**: Form → DB.

**Extensible**: Add Stripe, notifications.

Everything preserved except MVC views → Pure API ready!

