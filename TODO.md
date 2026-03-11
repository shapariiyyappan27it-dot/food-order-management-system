# Food Order Management System - Project Plan

## Project Overview
- **Project Name**: Food Order Management System
- **Type**: Full Stack Web Application
- **Core Functionality**: Digital menu management and order processing for a restaurant
- **Target Users**: Restaurant staff and customers

## Technology Stack
- **Backend**: Java, Spring Boot, Spring Data JPA
- **Database**: MySQL
- **Frontend**: HTML, CSS, JavaScript, Bootstrap
- **Architecture**: MVC with RESTful APIs

## Project Structure
```
guvi/
├── food-order-system/           # Spring Boot Project
│   ├── src/main/java/
│   │   └── com/restaurant/
│   │       ├── FoodOrderApplication.java
│   │       ├── model/
│   │       │   ├── MenuItem.java
│   │       │   └── Order.java
│   │       ├── repository/
│   │       │   ├── MenuItemRepository.java
│   │       │   └── OrderRepository.java
│   │       ├── service/
│   │       │   ├── MenuItemService.java
│   │       │   └── OrderService.java
│   │       ├── controller/
│   │       │   ├── MenuItemController.java
│   │       │   └── OrderController.java
│   │       ├── exception/
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   ├── ResourceNotFoundException.java
│   │       │   └── ValidationException.java
│   │       └── dto/
│   │           ├── MenuItemDTO.java
│   │           └── OrderDTO.java
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── data.sql
│   └── pom.xml
├── console-app/                 # Console-based simulation
│   └── src/
│       └── Main.java
└── frontend/
    ├── index.html
    ├── css/
    │   └── style.css
    └── js/
        └── app.js
```

## Features to Implement

### Phase 1: Console Application (Core Java)
- [ ] MenuItem class with all fields
- [ ] Order class with all fields
- [ ] ArrayList for menu items and orders
- [ ] HashMap for order items
- [ ] CRUD operations via console
- [ ] Input validation

### Phase 2: Web Application Backend
- [ ] Spring Boot setup with dependencies
- [ ] MySQL database configuration
- [ ] Entity classes (MenuItem, Order)
- [ ] Repository interfaces
- [ ] Service layer with business logic
- [ ] REST Controllers
- [ ] Exception handling
- [ ] Server-side validation

### Phase 3: Web Application Frontend
- [ ] Responsive HTML with Bootstrap
- [ ] CSS styling with Flexbox
- [ ] JavaScript for DOM manipulation
- [ ] Fetch API integration
- [ ] Dynamic rendering
- [ ] Client-side validation

## Database Schema

### MenuItems Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| item_name | VARCHAR(100) | NOT NULL |
| category | VARCHAR(20) | NOT NULL |
| price | DECIMAL(10,2) | NOT NULL |
| availability | BOOLEAN | DEFAULT TRUE |
| created_date | DATETIME | NOT NULL |

### Orders Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| customer_name | VARCHAR(100) | NOT NULL |
| total_amount | DECIMAL(10,2) | NOT NULL |
| order_status | VARCHAR(20) | NOT NULL |
| order_date | DATETIME | NOT NULL |

### OrderItems Table (Join Table)
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| order_id | BIGINT | FOREIGN KEY |
| menu_item_id | BIGINT | FOREIGN KEY |
| quantity | INT | NOT NULL |
| subtotal | DECIMAL(10,2) | NOT NULL |

## API Endpoints

### Menu Item APIs
- `GET /api/menuitems` - Get all menu items
- `GET /api/menuitems/{id}` - Get menu item by ID
- `GET /api/menuitems/category/{category}` - Search by category
- `POST /api/menuitems` - Create menu item
- `PUT /api/menuitems/{id}` - Update menu item
- `DELETE /api/menuitems/{id}` - Delete menu item

### Order APIs
- `GET /api/orders` - Get all orders
- `GET /api/orders/{id}` - Get order by ID
- `POST /api/orders` - Create new order
- `PUT /api/orders/{id}/status` - Update order status
- `DELETE /api/orders/{id}` - Delete order

## Validation Rules

### Menu Item
- Item Name: Required, not empty
- Price: Required, must be positive
- Category: Must be one of (Veg, Non-Veg, Beverage)

### Order
- Customer Name: Required, not empty
- Ordered Items: At least one item required
- Order Status: Must be one of (Placed, Preparing, Delivered)

## Progress Tracking
- [x] Phase 1: Console Application
- [x] Phase 2: Backend Development
- [x] Phase 3: Frontend Development

## Project Files Created

### Console Application (console-app/src/Main.java)
- MenuItem, Order, OrderItem classes
- Full CRUD operations with validation
- Category search functionality
- Sample data initialization

### Backend (food-order-system)
- **pom.xml**: Maven dependencies for Spring Boot, JPA, MySQL, Validation
- **application.properties**: Database and server configuration
- **Models**: MenuItem.java, Order.java, OrderItem.java (JPA entities)
- **Repositories**: MenuItemRepository.java, OrderRepository.java
- **Services**: MenuItemService.java, OrderService.java
- **Controllers**: MenuItemController.java, OrderController.java (REST APIs)
- **DTOs**: MenuItemDTO.java, OrderDTO.java
- **Exceptions**: ResourceNotFoundException, ValidationException, GlobalExceptionHandler

### Frontend (frontend/)
- **index.html**: Responsive UI with Bootstrap
- **css/style.css**: Custom styling with Flexbox
- **js/app.js**: DOM manipulation, Fetch API integration, async/await

## How to Run

### Prerequisites
- Java 17+
- MySQL Server (running on localhost:3306)
- Maven

### Database Setup
Create database manually:
```sql
CREATE DATABASE food_order_db;
```

Update application.properties with your MySQL credentials if different:
```
spring.datasource.username=root
spring.datasource.password=root
```

### Run Backend
```bash
cd food-order-system
mvn spring-boot:run
```

### Run Frontend
Open `frontend/index.html` in a browser

### Run Console App
```bash
cd console-app/src
javac Main.java
java Main
```

