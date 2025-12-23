# PlantUML Diagrams - Wonderland Toy Store

This document explains all PlantUML diagrams created for the Wonderland Toy Store project.

---

## 📊 Available Diagrams

### 1. **USECASE_DIAGRAM.puml** - Use Case Diagram
**Purpose**: Shows all user interactions and system features from a user perspective

**File**: `USECASE_DIAGRAM.puml`

**Key Elements**:
- **Actors**: Customer, Admin, System, Database
- **Use Cases**: 60+ use cases organized in 4 packages:
  - Customer Portal (17 use cases)
  - Admin Panel (24 use cases)
  - System & Security (7 use cases)
  - Database Operations (12 use cases)

**Relationships**:
- `-->` : Actor performing action
- `<<include>>` : Mandatory sub-feature
- `<<extend>>` : Optional variation

**Example Use Cases**:
```
Customer Portal:
├─ Register Account
├─ Login
├─ Browse Toys
├─ Search/Filter
├─ Add to Cart
├─ Checkout
├─ Place Order
└─ View Order History

Admin Panel:
├─ View Dashboard
├─ Manage Toys (Add/Edit/Delete)
├─ Manage Categories
├─ View Orders
├─ View Customers
└─ Generate Reports
```

**How to View**:
- Online: Visit https://www.plantuml.com/plantuml/uml/
- Paste the entire content of USECASE_DIAGRAM.puml
- Click "Submit"
- Or use PlantUML IDE/plugin in your editor

---

### 2. **CLASS_DIAGRAM.puml** - Class Diagram
**Purpose**: Shows the system's object-oriented structure and relationships

**File**: `CLASS_DIAGRAM.puml`

**Key Sections**:

#### Models Package
```
User {
  - userId: int
  - username: String
  - role: UserRole (CUSTOMER | ADMIN)
}

Toy {
  - toyId: int
  - toyName: String
  - price: BigDecimal
  - stockQuantity: int
}

Order {
  - orderId: int
  - totalAmount: BigDecimal
  - status: OrderStatus
}
```

#### Services Package
```
AuthService {
  + login(username, password): User
  + register(user, password): boolean
}

OrderService {
  + placeOrder(userId, address): Order
  + getOrderStatistics(): OrderStatistics
}

ToyService {
  + createToy(toy): int
  + getAllToys(): List<Toy>
  + getLowStockToys(): List<Toy>
}
```

#### DAO Package
```
UserDAO → Handles user database operations
ToyDAO → Handles toy database operations
OrderDAO → Handles order database operations
CartDAO → Handles cart database operations
```

#### Controllers Package
```
AdminDashboardController
LoginController
CartController
CheckoutController
```

**Relationships**:
- `-->` : Uses / Depends on
- `--o` : Has / Composition

---

### 3. **SEQUENCE_DIAGRAMS.puml** - Sequence Diagrams
**Purpose**: Shows step-by-step interactions between components over time

**File**: `SEQUENCE_DIAGRAMS.puml`

**Contains 5 Sequence Diagrams**:

#### Diagram 1: User Registration Flow
```
Customer → RegisterController
  ↓ Validate Input
Controller → AuthService
  ↓ Hash Password
Service → PasswordUtil
  ↓ Generate BCrypt
PasswordUtil → UserDAO
  ↓ Insert User
UserDAO → MySQL
  ↓ Store in Database
Database → Customer (Success, Auto-login)
```

#### Diagram 2: User Login Flow
```
Customer → LoginController
  ↓ Submit Credentials
Controller → AuthService
  ↓ Find User
AuthService → UserDAO
  ↓ Query Database
UserDAO → MySQL
  ↓ Return User
MySQL → PasswordUtil
  ↓ Verify Password Match
PasswordUtil → Customer (Success/Failure)
```

#### Diagram 3: Add to Cart Flow
```
Customer → ToysController
  ↓ Click "Add to Cart"
Controller → CartService
  ↓ Validate Stock
Service → ToyDAO
  ↓ Get Toy Info
DAO → MySQL
  ↓ Return Toy
MySQL → CartDAO
  ↓ Insert Cart Item
CartDAO → Customer (Success)
```

#### Diagram 4: Place Order Flow
```
Customer → CheckoutController
  ↓ Enter Shipping Address
Controller → OrderService
  ↓ Validate Cart
Service → CartDAO
  ↓ Calculate Totals
CartDAO → MySQL (Subtotal + Tax + Shipping)
MySQL → OrderDAO
  ↓ Create Order
OrderDAO → MySQL
  ↓ Insert Order Items
MySQL → ToyDAO
  ↓ Update Stock
ToyDAO → CartDAO
  ↓ Clear Cart
CartDAO → Customer (Confirmation)
```

#### Diagram 5: Admin Dashboard Load
```
Admin → AdminDashboardController
  ↓ Load Dashboard
Controller → OrderService
  ↓ Get Statistics
Service → OrderDAO
  ↓ Query Orders
DAO → MySQL (Count, Sum Revenue)
MySQL → ToyService
  ↓ Get Inventory
ToyService → ToyDAO
  ↓ Low Stock Items
DAO → MySQL
MySQL → UserDAO
  ↓ Get Customer Count
UserDAO → MySQL
MySQL → Controller
  ↓ Populate UI
Controller → Admin (Dashboard Ready)
```

---

### 4. **ER_DIAGRAM.puml** - Entity Relationship Diagram
**Purpose**: Shows database table structure and relationships

**File**: `ER_DIAGRAM.puml`

**Tables**:

```
users
├─ user_id (PK)
├─ username (UNIQUE)
├─ email (UNIQUE)
├─ password_hash
├─ full_name
├─ role (ENUM)
└─ created_at

categories
├─ category_id (PK)
├─ category_name
├─ description
└─ created_at

toys
├─ toy_id (PK)
├─ toy_name
├─ description
├─ price
├─ stock_quantity
├─ category_id (FK)
├─ image_url
├─ created_at
└─ updated_at

orders
├─ order_id (PK)
├─ user_id (FK)
├─ subtotal
├─ tax_amount
├─ shipping_cost
├─ total_amount
├─ status
├─ shipping_address
└─ created_at

order_items
├─ order_item_id (PK)
├─ order_id (FK)
├─ toy_id (FK)
├─ quantity
└─ unit_price

cart
├─ cart_item_id (PK)
├─ user_id (FK)
├─ toy_id (FK)
├─ quantity
└─ added_at

sales_reports
├─ report_id (PK)
├─ report_date
├─ total_sales
├─ total_orders
├─ total_customers
├─ avg_order_value
└─ top_product_id (FK)
```

**Key Relationships**:
```
users ||--o{ orders        (1 user → many orders)
users ||--o{ cart          (1 user → many cart items)
categories ||--o{ toys     (1 category → many toys)
toys ||--o{ order_items    (1 toy → many order items)
toys ||--o{ cart           (1 toy → many cart items)
orders ||--o{ order_items  (1 order → many items)
orders ||--o{ sales_reports
```

---

### 5. **DEPLOYMENT_AND_ARCHITECTURE.puml** - System Architecture
**Purpose**: Shows deployment architecture and system components

**File**: `DEPLOYMENT_AND_ARCHITECTURE.puml`

**Contains 3 Sub-Diagrams**:

#### Diagram 1: Deployment Architecture
```
Client Layer
├─ JavaFX Desktop Application
│  ├─ Admin Dashboard UI
│  ├─ Customer Portal UI
│  └─ Cart & Checkout UI
│
Application Layer
├─ Controllers (UI Logic)
├─ Services (Business Logic)
├─ DAO (Data Access)
├─ Utilities
│  ├─ Database (HikariCP)
│  ├─ PasswordUtil (BCrypt)
│  ├─ SceneManager
│  └─ CSVExporter
│
Data Layer
├─ MySQL Database
│  ├─ users table
│  ├─ toys table
│  ├─ orders table
│  ├─ categories table
│  ├─ cart table
│  └─ order_items table
│
External Services
├─ File System
│  ├─ Product Images
│  ├─ CSS Styles
│  └─ FXML Layouts
```

#### Diagram 2: 3-Tier Architecture
```
Tier 1: Presentation Layer (JavaFX)
├─ Admin Dashboard
├─ Customer Dashboard
├─ Shopping Cart
├─ Login/Register

Tier 2: Business Logic Layer
├─ Controllers
├─ Services
│  ├─ AuthService
│  ├─ OrderService
│  ├─ ToyService
│  ├─ CartService
│  └─ ReportService
└─ Utilities

Tier 3: Data Access & Storage
├─ DAOs
├─ Database Connection Pool
└─ MySQL Database
```

#### Diagram 3: Component Interaction
Shows how components interact during admin dashboard initialization:
```
1. AdminDashboardController loads
2. Requests order statistics from OrderService
3. OrderService queries OrderDAO
4. OrderDAO fetches from MySQL
5. Returns statistics to Controller
6. UI updates with all data
```

---

## 🎨 How to Use These Diagrams

### Online Viewer
1. Go to https://www.plantuml.com/plantuml/uml/
2. Copy content from any `.puml` file
3. Paste into the editor
4. Click "Submit" to generate diagram

### IntelliJ IDEA
1. Install "PlantUML Integration" plugin
2. Open any `.puml` file
3. Right-click → "Diagrams" → "Show Diagram"
4. View generates automatically

### VS Code
1. Install "PlantUML" extension
2. Open any `.puml` file
3. Press `Alt + D` to preview
4. Diagram appears in side panel

### Command Line
```bash
# Install PlantUML (requires Java)
# Then run:
plantuml USECASE_DIAGRAM.puml
plantuml CLASS_DIAGRAM.puml
plantuml SEQUENCE_DIAGRAMS.puml
plantuml ER_DIAGRAM.puml
plantuml DEPLOYMENT_AND_ARCHITECTURE.puml

# Generates PNG/SVG files
```

---

## 📝 PlantUML Syntax Quick Reference

### Use Case Diagram
```plantuml
actor Customer
usecase "Add to Cart" as UC1
Customer --> UC1
UC1 --> (Checkout) : <<include>>
UC1 --> (Apply Discount) : <<extend>>
```

### Class Diagram
```plantuml
class User {
  - userId: int
  - username: String
  --
  + isAdmin(): boolean
}

User --> Order : places
User o-- CartItem : has
```

### Sequence Diagram
```plantuml
actor User
participant Service
database Database
User -> Service: 1. Request
Service -> Database: 2. Query
Database -> Service: 3. Result
Service -> User: 4. Response
```

### Entity Relationship
```plantuml
entity users {
  *user_id : INT [PK]
  --
  username : VARCHAR(50)
}

users ||--o{ orders : "places"
```

### Deployment
```plantuml
artifact "Application" as APP
database "MySQL" as DB
APP --> DB : JDBC
```

---

## 🔍 Diagram Descriptions

| Diagram | Type | Size | Purpose |
|---------|------|------|---------|
| USECASE_DIAGRAM.puml | Use Case | 60 use cases | Show user interactions |
| CLASS_DIAGRAM.puml | Class | 20+ classes | Show OOP structure |
| SEQUENCE_DIAGRAMS.puml | Sequence | 5 flows | Show step-by-step interactions |
| ER_DIAGRAM.puml | Entity Relationship | 7 tables | Show database schema |
| DEPLOYMENT_AND_ARCHITECTURE.puml | Deployment | 3 diagrams | Show system architecture |

---

## 📊 Diagram Statistics

### USECASE_DIAGRAM.puml
- **Total Use Cases**: 60
- **Actors**: 4 (Customer, Admin, System, Database)
- **Packages**: 4
- **Relationships**: Include/Extend relationships

### CLASS_DIAGRAM.puml
- **Classes**: 25+
- **Enums**: 2 (UserRole, OrderStatus)
- **Methods**: 50+
- **Dependencies**: 40+

### SEQUENCE_DIAGRAMS.puml
- **Flows**: 5 major user journeys
- **Participants**: Controllers → Services → DAOs → Database
- **Steps**: 15-20 per flow

### ER_DIAGRAM.puml
- **Tables**: 7
- **Primary Keys**: 7
- **Foreign Keys**: 8
- **Total Columns**: 40+

### DEPLOYMENT_AND_ARCHITECTURE.puml
- **Components**: 30+
- **Layers**: 4 (Client, Application, Data Access, Data)
- **Technologies**: JavaFX, Java, MySQL, HikariCP

---

## 🎯 Use Cases for Each Diagram

### When to Use USECASE_DIAGRAM
- **Stakeholder presentations**: Show what the system can do
- **Requirements gathering**: Understand user needs
- **Feature planning**: Identify all use cases
- **User story mapping**: Map stories to use cases

### When to Use CLASS_DIAGRAM
- **Design documentation**: Show OOP structure
- **Code reviews**: Understand relationships
- **Team onboarding**: New developers understand architecture
- **Design patterns**: Show MVC/DAO patterns

### When to Use SEQUENCE_DIAGRAMS
- **Process documentation**: Show step-by-step flows
- **Debugging**: Understand component interactions
- **Testing**: Create test cases from flows
- **API documentation**: Show request/response flows

### When to Use ER_DIAGRAM
- **Database design**: Understand schema
- **Data modeling**: Plan relationships
- **Data migration**: Understand dependencies
- **Backup/recovery**: Know table dependencies

### When to Use DEPLOYMENT_AND_ARCHITECTURE
- **System design**: Show overall architecture
- **Infrastructure planning**: Understand components
- **Deployment**: Know what goes where
- **Scaling**: Understand bottlenecks

---

## 🚀 Exporting Diagrams

### Export to PNG
```bash
plantuml -Tpng USECASE_DIAGRAM.puml
# Creates: USECASE_DIAGRAM.png
```

### Export to SVG (Vector)
```bash
plantuml -Tsvg USECASE_DIAGRAM.puml
# Creates: USECASE_DIAGRAM.svg
```

### Export to PDF
```bash
plantuml -Tpdf USECASE_DIAGRAM.puml
# Creates: USECASE_DIAGRAM.pdf
```

---

## 📚 Additional Resources

- **PlantUML Official**: https://plantuml.com
- **Syntax Guide**: https://plantuml.com/guide
- **Real-World Examples**: https://real-world-plantuml.com
- **Online Editor**: https://www.plantuml.com/plantuml/uml/

---

## ✅ Summary

You now have **5 comprehensive PlantUML diagrams** covering:
1. ✅ **Use Cases** - What the system does
2. ✅ **Classes** - How it's built
3. ✅ **Sequences** - How flows work
4. ✅ **Database** - How data is organized
5. ✅ **Architecture** - How it's deployed

All files are ready to use and can be viewed in:
- Online PlantUML editor
- IntelliJ IDEA (with plugin)
- VS Code (with extension)
- Exported as PNG/SVG/PDF

---

**Generated**: December 23, 2025  
**Project**: Wonderland Toy Store  
**Version**: 1.0.0

