# Wonderland Toy Store - Complete System Report
**Generated:** December 23, 2025

---

## 📋 Executive Summary

**Wonderland Toy Store** is a comprehensive JavaFX-based e-commerce application for a toy store. The system includes:
- **Customer Interface**: Browse toys, shopping cart, checkout, order history
- **Admin Interface**: Dashboard, inventory management, customer management, order management, and sales reports
- **Secure Backend**: MySQL database, user authentication, password hashing, connection pooling
- **Real-time Operations**: Live clock, dynamic data updates, inventory alerts

**Technology Stack:**
- **Frontend**: JavaFX 21.0.6 (GUI)
- **Backend**: Java 21 (Core Logic)
- **Database**: MySQL 8.x
- **Build Tool**: Maven
- **Key Libraries**: HikariCP (connection pooling), BCrypt (password hashing), SLF4J (logging)

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                     WONDERLAND TOY STORE                │
└────────────────┬──────────────────────────┬─────────────┘
                 │                          │
        ┌────────▼────────┐      ┌──────────▼────────┐
        │  CUSTOMER FLOW  │      │   ADMIN FLOW      │
        └────────┬────────┘      └──────────┬────────┘
                 │                          │
         ┌───────┴───────┐          ┌──────┴──────┐
         │               │          │             │
      Login/          Dashboard   Dashboard    Manage
      Register        Toys         Orders      Inventory
         │               │          │             │
         └───────┬───────┘          └──────┬──────┘
                 │                         │
                 └──────────┬──────────────┘
                            │
                ┌───────────▼──────────┐
                │  Controllers Layer   │
                │  (UI Logic)          │
                └───────────┬──────────┘
                            │
                ┌───────────▼──────────┐
                │  Services Layer      │
                │  (Business Logic)    │
                └───────────┬──────────┘
                            │
                ┌───────────▼──────────┐
                │  DAO Layer           │
                │  (Data Access)       │
                └───────────┬──────────┘
                            │
                ┌───────────▼──────────┐
                │  MySQL Database      │
                │  (Data Storage)      │
                └──────────────────────┘
```

---

## 📁 Project Structure

```
WonderlandToyStore/
├── src/main/java/com/example/wonderlandtoystore/
│   ├── Main.java                          ← Application Entry Point
│   ├── controllers/                       ← UI Logic Controllers
│   │   ├── AdminDashboardController.java
│   │   ├── AdminManageToysController.java
│   │   ├── AdminManageCategoriesController.java
│   │   ├── AdminViewOrdersController.java
│   │   ├── AdminViewCustomersController.java
│   │   ├── AdminReportsController.java
│   │   ├── DashboardController.java
│   │   ├── LoginController.java
│   │   ├── RegisterController.java
│   │   ├── ToysController.java
│   │   ├── CartController.java
│   │   ├── CheckoutController.java
│   │   └── OrderHistoryController.java
│   ├── services/                          ← Business Logic
│   │   ├── AuthService.java              (User authentication)
│   │   ├── OrderService.java             (Order management)
│   │   ├── ToyService.java               (Inventory management)
│   │   ├── CartService.java              (Shopping cart)
│   │   └── ReportService.java            (Sales reports)
│   ├── dao/                               ← Database Access
│   │   ├── UserDAO.java
│   │   ├── ToyDAO.java
│   │   ├── OrderDAO.java
│   │   ├── CartDAO.java
│   │   ├── CategoryDAO.java
│   │   └── ReportDAO.java
│   ├── models/                            ← Data Models
│   │   ├── User.java
│   │   ├── Toy.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── CartItem.java
│   │   ├── Category.java
│   │   ├── SalesReport.java
│   │   └── ProductSalesReport.java
│   ├── utils/                             ← Utilities
│   │   ├── Database.java                 (Connection pooling)
│   │   ├── SceneManager.java             (Scene navigation)
│   │   ├── PasswordUtil.java             (Password hashing)
│   │   ├── CSVExporter.java              (CSV export)
│   │   └── ImageMapper.java              (Image handling)
│   └── tools/                             ← Development Tools
│       ├── UpdateToyImages.java
│       └── ImageResourceTester.java
├── src/main/resources/
│   ├── views/                             ← FXML UI Layouts
│   │   ├── admin_dashboard.fxml
│   │   ├── admin_manage_toys.fxml
│   │   ├── admin_manage_categories.fxml
│   │   ├── admin_view_orders.fxml
│   │   ├── admin_view_customers.fxml
│   │   ├── admin_reports.fxml
│   │   ├── dashboard.fxml
│   │   ├── login.fxml
│   │   ├── register.fxml
│   │   ├── toys.fxml
│   │   ├── cart.fxml
│   │   ├── checkout.fxml
│   │   └── order_history.fxml
│   ├── css/                               ← Styling
│   │   ├── global.css
│   │   ├── admin.css
│   │   ├── dashboard.css
│   │   ├── toys.css
│   │   ├── cart.css
│   │   ├── checkout.css
│   │   └── order_history.css
│   ├── db/                                ← Database SQL
│   │   ├── wonderland_full_setup.sql
│   │   └── wonderland_full_setup.mysql.txt
│   └── assets/images/                     ← Product Images
│       ├── 3D_Castle_Puzzle.jpg
│       ├── Animal_Safari_Puzzle.jpg
│       └── [Multiple toy images]
├── pom.xml                                ← Maven Configuration
└── README.md                              ← Documentation
```

---

## 🗄️ Database Schema

### Core Tables

#### `users`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
user_id          | INT PK        | Auto-increment primary key
username         | VARCHAR(50)   | Unique, login identifier
email            | VARCHAR(100)  | Unique email
password_hash    | VARCHAR(255)  | Bcrypt hashed password
full_name        | VARCHAR(100)  | User's full name
role             | ENUM          | 'CUSTOMER' or 'ADMIN'
created_at       | DATETIME      | Account creation timestamp
```

#### `toys`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
toy_id           | INT PK        | Auto-increment
toy_name         | VARCHAR(100)  | Product name
description      | TEXT          | Detailed description
price            | DECIMAL(10,2) | Product price in PKR
stock_quantity   | INT           | Current inventory
category_id      | INT FK        | References categories
image_url        | VARCHAR(255)  | Path to product image
created_at       | DATETIME      | Record creation time
updated_at       | DATETIME      | Last update time
```

#### `categories`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
category_id      | INT PK        | Auto-increment
category_name    | VARCHAR(50)   | Category name
description      | TEXT          | Category description
created_at       | DATETIME      | Record creation
```

#### `orders`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
order_id         | INT PK        | Auto-increment
user_id          | INT FK        | References users
subtotal         | DECIMAL(10,2) | Before tax/shipping
tax_amount       | DECIMAL(10,2) | Calculated tax (7.5%)
shipping_cost    | DECIMAL(10,2) | 0 or 250 PKR
total_amount     | DECIMAL(10,2) | Final total
status           | ENUM          | PENDING, COMPLETED, etc.
shipping_address | VARCHAR(255)  | Delivery address
created_at       | DATETIME      | Order date
```

#### `order_items`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
order_item_id    | INT PK        | Auto-increment
order_id         | INT FK        | References orders
toy_id           | INT FK        | References toys
quantity         | INT           | Items ordered
unit_price       | DECIMAL(10,2) | Price at purchase
```

#### `cart`
```
Column           | Type          | Notes
─────────────────┼───────────────┼──────────────────────────
cart_item_id     | INT PK        | Auto-increment
user_id          | INT FK        | References users
toy_id           | INT FK        | References toys
quantity         | INT           | Items in cart
added_at         | DATETIME      | When added
```

---

## 🔐 Security Features

### Authentication Flow
```
1. User Registration
   └─ Password → BCrypt Hash → Stored in DB

2. User Login
   ├─ Username/Email lookup
   ├─ BCrypt verify password
   ├─ Create session (SceneManager)
   └─ Load user dashboard

3. Admin Access
   ├─ Check user.role == ADMIN
   ├─ Block non-admins
   └─ Log unauthorized attempts
```

### Password Hashing
- **Algorithm**: BCrypt (strength: 12)
- **Library**: `at.favre.lib:bcrypt:0.10.2`
- **Location**: `PasswordUtil.java`

### Database Connection Pooling
- **Library**: HikariCP 5.1.0
- **Max Connections**: 10
- **Min Idle**: 2
- **Timeout**: 30 seconds
- **Benefits**: Fast connection reuse, reduced overhead

---

## 🎛️ Core Components

### 1. Controllers (UI Logic Layer)

#### AdminDashboardController
**Purpose**: Main admin dashboard
**Responsibilities**:
- Display 8 key metrics (orders, revenue, inventory)
- Show 10 most recent orders
- Display low stock alerts
- Provide navigation to other admin screens
- Real-time clock updates

**Key Methods**:
- `initialize()` - Setup on page load
- `loadStatistics()` - Fetch and display metrics
- `loadRecentOrders()` - Display last 10 orders
- `loadLowStockAlerts()` - Show inventory warnings
- `startClock()` - Real-time clock (updates every 1 second)

**Statistics Displayed**:
```
Total Orders          → Count of all orders
Pending Orders        → Orders awaiting processing
Total Revenue         → Sum of order totals
Total Customers       → Active user count
Total Toys            → Products in catalog
Low Stock Items       → Count < 10 units
Out of Stock Items    → Count = 0 units
Total Categories      → Product categories
```

#### AdminManageToysController
**Purpose**: Add, edit, delete toys
**Responsibilities**:
- Display all toys in table
- Create new toys
- Update existing toys
- Delete toys
- Update stock quantities

#### AdminManageCategoriesController
**Purpose**: Manage product categories
**Responsibilities**:
- Create new categories
- Edit category details
- Delete categories
- Prevent deletion if toys exist in category

#### AdminViewOrdersController
**Purpose**: View all customer orders
**Responsibilities**:
- Display order history
- View order details
- Filter by status
- Update order status

#### AdminViewCustomersController
**Purpose**: View registered customers
**Responsibilities**:
- List all customers
- View customer details
- See customer purchase history

#### AdminReportsController
**Purpose**: Sales analytics and reporting
**Responsibilities**:
- Generate daily/weekly/monthly reports
- Show revenue trends
- Display top-selling products
- Export reports to CSV

#### DashboardController
**Purpose**: Customer home page
**Responsibilities**:
- Display featured toys
- Show categories
- Provide navigation
- Display search functionality

#### LoginController
**Purpose**: User authentication
**Responsibilities**:
- Username/password validation
- Redirect to dashboard on success
- Show error messages
- Navigate to registration

#### RegisterController
**Purpose**: New user registration
**Responsibilities**:
- Validate input (username, email, password)
- Check for duplicate username/email
- Hash password with BCrypt
- Create new user account
- Auto-login after registration

#### ToysController
**Purpose**: Customer product browsing
**Responsibilities**:
- Display all toys
- Filter by category
- Search functionality
- Add to cart
- View toy details

#### CartController
**Purpose**: Shopping cart management
**Responsibilities**:
- Display cart items
- Update quantities
- Remove items
- Show subtotal/tax/shipping
- Navigate to checkout

#### CheckoutController
**Purpose**: Purchase finalization
**Responsibilities**:
- Collect shipping address
- Apply discount codes
- Show final totals
- Process payment
- Create order

#### OrderHistoryController
**Purpose**: Customer order history
**Responsibilities**:
- List customer's past orders
- View order details
- Show order status
- Track shipments

---

### 2. Services (Business Logic Layer)

#### AuthService
**Purpose**: User authentication and registration
**Key Methods**:
```java
login(username, password)
  → Validates credentials
  → Returns User object or null
  
register(user, password)
  → Hashes password
  → Creates new user in DB
  → Returns success/failure
  
validatePassword(password)
  → Checks complexity rules
  → Returns validation result
```

#### OrderService
**Purpose**: Order management and calculations
**Key Methods**:
```java
placeOrder(userId, shippingAddress)
  → Validates cart
  → Calculates totals
  → Creates order in DB
  → Returns Order object

getOrderStatistics()
  → Returns: total orders, pending count, revenue
  
getAllOrders()
  → Returns all orders

getOrdersByStatus(status)
  → Filters orders by status

updateOrderStatus(orderId, newStatus)
  → Updates order in DB
```

**Pricing Calculations**:
```
Subtotal = Sum of (price × quantity)
Tax = Subtotal × 7.5% (GST)
Shipping = 0 if subtotal ≥ PKR 10,000
         = PKR 250 otherwise
Total = Subtotal + Tax + Shipping
```

#### ToyService
**Purpose**: Product inventory management
**Key Methods**:
```java
createToy(toy)
  → Validates data
  → Creates toy in DB
  
updateToy(toy)
  → Updates product details
  → Validates before saving

deleteToy(toyId)
  → Removes toy from DB

getAllToys()
  → Returns all products

getToysByCategory(categoryId)
  → Filters by category

getLowStockToys()
  → Returns toys with quantity < 10

getOutOfStockToys()
  → Returns toys with quantity = 0

getAllCategories()
  → Returns all categories
```

**Stock Threshold**: 10 units (LOW_STOCK_THRESHOLD)

#### CartService
**Purpose**: Shopping cart operations
**Key Methods**:
```java
addToCart(userId, toyId, quantity)
  → Adds item to cart
  → Checks stock availability

removeFromCart(userId, cartItemId)
  → Removes item from cart

updateQuantity(userId, cartItemId, quantity)
  → Updates item quantity

getCartItems(userId)
  → Returns all items in cart

getCartSummary(userId)
  → Calculates totals and pricing

clearCart(userId)
  → Empties the cart

validateCart(userId)
  → Checks stock and prices are current
```

#### ReportService
**Purpose**: Sales analytics and reporting
**Key Methods**:
```java
getDailySalesReport(date)
  → Returns revenue for specific day

getWeeklySalesReport(week)
  → Returns 7-day summary

getMonthlySalesReport(month)
  → Returns monthly totals

getTopSellingProducts(limit)
  → Returns best-selling items

getProductSalesReport()
  → Returns sales by product
```

---

### 3. Data Access Layer (DAO)

#### UserDAO
**Operations**: CRUD for users
```java
createUser(user)           → Insert new user
findById(userId)           → Get user by ID
findByUsername(username)   → Get user by username
findByEmail(email)         → Get user by email
getAllCustomers()          → Get all non-admin users
updateUser(user)           → Update user details
deleteUser(userId)         → Remove user
```

#### ToyDAO
**Operations**: CRUD for toys
```java
createToy(toy)             → Insert new toy
findById(toyId)            → Get toy by ID
getAllToys()               → Get all toys
getToysByCategory(catId)   → Get toys in category
updateToy(toy)             → Update toy details
deleteToy(toyId)           → Remove toy
updateStock(toyId, qty)    → Update stock quantity
```

#### OrderDAO
**Operations**: CRUD for orders
```java
createOrder(order)         → Insert new order
findById(orderId)          → Get order by ID
getAllOrders()             → Get all orders
getOrdersByUserId(userId)  → Get user's orders
getOrdersByStatus(status)  → Get orders by status
updateOrderStatus(id, st)  → Update status
```

#### CartDAO
**Operations**: CRUD for cart
```java
addItem(userId, toyId, qty)    → Add to cart
removeItem(cartItemId)         → Remove from cart
getCartItems(userId)           → Get all cart items
updateQuantity(itemId, qty)    → Update quantity
clearCart(userId)              → Empty cart
```

#### CategoryDAO
**Operations**: CRUD for categories
```java
createCategory(category)   → Insert new category
findById(categoryId)       → Get category by ID
getAllCategories()         → Get all categories
updateCategory(category)   → Update details
deleteCategory(categoryId) → Remove category
```

#### ReportDAO
**Operations**: Query for reports
```java
getSalesByDate(date)       → Get sales on date
getSalesByDateRange(start, end)  → Range query
getProductSales()          → Sales by product
getCustomerStats()         → Customer metrics
```

---

### 4. Models (Data Objects)

#### User
```java
Attributes:
  - userId: int
  - username: String (unique)
  - email: String (unique)
  - passwordHash: String (encrypted)
  - fullName: String
  - role: UserRole (CUSTOMER | ADMIN)
  - createdAt: LocalDateTime

Methods:
  - isAdmin(): boolean
  - getters/setters
```

#### Toy
```java
Attributes:
  - toyId: int
  - toyName: String
  - description: String
  - price: BigDecimal
  - stockQuantity: int
  - categoryId: int
  - categoryName: String
  - imageUrl: String
  - createdAt: LocalDateTime

Methods:
  - getFormattedPrice(): String (with currency)
  - isInStock(): boolean
  - isLowStock(): boolean
  - getters/setters
```

#### Order
```java
Attributes:
  - orderId: int
  - userId: int
  - subtotal: BigDecimal
  - taxAmount: BigDecimal
  - shippingCost: BigDecimal
  - totalAmount: BigDecimal
  - status: OrderStatus (PENDING, COMPLETED, CANCELLED)
  - shippingAddress: String
  - createdAt: LocalDateTime
  - orderItems: List<OrderItem>

Methods:
  - getFormattedTotal(): String
  - getFormattedOrderDate(): String
  - getTotalItems(): int
  - getters/setters
```

#### OrderItem
```java
Attributes:
  - orderItemId: int
  - orderId: int
  - toyId: int
  - quantity: int
  - unitPrice: BigDecimal
```

#### CartItem
```java
Attributes:
  - cartItemId: int
  - userId: int
  - toyId: int
  - quantity: int
  - addedAt: LocalDateTime
```

#### Category
```java
Attributes:
  - categoryId: int
  - categoryName: String
  - description: String
  - createdAt: LocalDateTime
```

---

## 🔄 Application Flow

### User Registration Flow
```
User Enters Registration Page
          ↓
User fills: Username, Email, Password, Full Name
          ↓
RegisterController validates input
  ├─ Username not duplicate
  ├─ Email not duplicate
  ├─ Password meets complexity
  └─ All fields required
          ↓
AuthService hashes password (BCrypt)
          ↓
UserDAO creates user in database
          ↓
User auto-logged in
          ↓
Redirect to Dashboard
```

### Login Flow
```
User enters credentials
          ↓
LoginController receives input
          ↓
AuthService finds user by username
          ↓
BCrypt verifies password hash
          ↓
If valid:
  ├─ Set currentUser in SceneManager
  ├─ Redirect to appropriate dashboard
  │  (Admin → Admin Dashboard, Customer → Customer Dashboard)
  └─ Log successful login
          ↓
If invalid:
  ├─ Show error message
  └─ Stay on login page
```

### Shopping Flow
```
Customer on Toys Page
          ↓
Browse/Search products
          ↓
Click "Add to Cart"
          ↓
CartService validates:
  ├─ Toy is in stock
  ├─ Quantity available
  └─ User exists
          ↓
CartDAO inserts to cart table
          ↓
Cart updated (count badge)
          ↓
Customer continues shopping OR
Goes to Cart Review
          ↓
Review Cart:
  ├─ View items
  ├─ Update quantities
  ├─ Remove items
  └─ See subtotal/tax/shipping
          ↓
Proceed to Checkout
          ↓
Enter Shipping Address
          ↓
OrderService creates order:
  ├─ Insert to orders table
  ├─ Insert order_items records
  ├─ Update toy stock
  └─ Clear cart
          ↓
Show confirmation
          ↓
Redirect to Order History
```

### Admin Dashboard Flow
```
Admin Logs In
          ↓
AdminDashboardController initialize()
          ↓
Check if user is ADMIN
          ↓
If not: Show error & logout
          ↓
If yes:
  ├─ Display admin name
  ├─ setupTables() - Configure table columns
  ├─ loadStatistics() - Fetch 8 metrics
  ├─ loadRecentOrders() - Get last 10 orders
  ├─ loadLowStockAlerts() - Get < 10 stock items
  └─ startClock() - Real-time clock (1 sec updates)
          ↓
Dashboard Ready
  ├─ Statistics cards display
  ├─ Recent orders table populated
  ├─ Low stock alerts visible
  ├─ Navigation buttons available
  └─ Refresh button updates data
          ↓
Admin can navigate to:
  ├─ Manage Toys
  ├─ Manage Categories
  ├─ View Orders (all)
  ├─ View Customers
  └─ Generate Reports
```

---

## 💰 Pricing & Tax Calculation

### Constants
```java
TAX_RATE = 7.5%  // GST (Goods and Services Tax)
FREE_SHIPPING_THRESHOLD = PKR 10,000.00
STANDARD_SHIPPING = PKR 250.00 (if subtotal < 10,000)
```

### Calculation Example
```
Item 1: Puzzle (PKR 500) × 2 = PKR 1,000
Item 2: Doll (PKR 300) × 3 = PKR 900
───────────────────────────────
Subtotal = PKR 1,900

Tax = 1,900 × 0.075 = PKR 142.50

Shipping:
  If Subtotal < 10,000: PKR 250
  If Subtotal ≥ 10,000: PKR 0 (FREE)
  → PKR 250 (in this case)

Total = 1,900 + 142.50 + 250 = PKR 2,292.50
```

---

## 📊 Database Relationships

```
                    ┌─────────────┐
                    │   users     │
                    │  (id, PK)   │
                    └──────┬──────┘
                           │
            ┌──────────────┼──────────────┐
            │              │              │
      1 user has      1 user has     1 user has
      many orders    many carts      many reviews
            │              │              │
    ┌───────▼────────┐ ┌───┴────────┐   │
    │    orders      │ │   cart     │   │
    │  (orderId, FK) │ │(cartItemId)│   │
    └────────┬───────┘ │   (FK)     │   │
             │         └────┬───────┘   │
    many orders have         │          │
    many order_items    ┌─────┴──────┐  │
             │          │   toys     │  │
    ┌────────▼────────┐ │  (id, PK)  │◄─┘
    │  order_items    │ │            │
    │  (orderItemId)  │ │ ┌──────┐   │
    └─────────────────┘ │ │cat   │   │
                        │ │_id   │   │
                        └─┼──────┘   │
                          │          │
                    ┌─────┴────────┐ │
                    │ categories   │ │
                    │ (categoryId) │ │
                    └──────────────┘ │
                                     │
                      1 category has
                      many toys
```

---

## 🎨 UI/UX Components

### FXML Views (20 Files)
- **Admin Views** (6): Dashboard, Manage Toys, Manage Categories, View Orders, View Customers, Reports
- **Customer Views** (7): Home, Browse Toys, Cart, Checkout, Order History, Login, Register
- **Shared Views** (2): Home Content, Footer

### CSS Styling
- **global.css** - Global styles, colors, fonts
- **admin.css** - Admin-specific styling
- **dashboard.css** - Dashboard layout
- **toys.css** - Product grid/table styling
- **cart.css** - Cart page styling
- **checkout.css** - Checkout form styling
- **order_history.css** - Order history view

### Images
- Product images (20+): toy pictures
- Category images (6): category icons
- UI assets: backgrounds, icons

---

## 🚀 Key Features

### ✅ Completed Features

#### Customer Features
- [x] User Registration with validation
- [x] Secure Login with BCrypt
- [x] Browse Toys by Category
- [x] Search Functionality
- [x] Shopping Cart (Add/Remove/Update)
- [x] Checkout Process
- [x] Order History
- [x] Order Tracking
- [x] Real-time Price Calculation
- [x] Tax & Shipping Calculation

#### Admin Features
- [x] Admin Dashboard with 8 Metrics
- [x] Real-time Clock
- [x] Recent Orders Overview (Last 10)
- [x] Low Stock Alerts (< 10 units)
- [x] Out of Stock Alerts (0 units)
- [x] Toy Management (Add/Edit/Delete)
- [x] Category Management
- [x] View All Orders
- [x] View All Customers
- [x] Sales Reports (Daily/Weekly/Monthly)
- [x] Export Reports to CSV
- [x] Top Products Reporting
- [x] Revenue Tracking

#### Technical Features
- [x] Connection Pooling (HikariCP)
- [x] Password Hashing (BCrypt)
- [x] Role-based Access Control
- [x] Input Validation
- [x] Error Handling
- [x] Logging
- [x] Responsive UI (JavaFX)
- [x] Database Optimization

---

## 🔧 Configuration

### Database Setup
```properties
URL: jdbc:mysql://127.0.0.1:3306/wonderland_toystore
USER: root
PASSWORD: admin  (Change this!)
DRIVER: com.mysql.cj.jdbc.Driver
```

### Connection Pool Settings
```properties
MAX_POOL_SIZE: 10
MIN_IDLE: 2
CONNECTION_TIMEOUT: 30 seconds
IDLE_TIMEOUT: 10 minutes
MAX_LIFETIME: 30 minutes
```

### Application Settings
```properties
GUEST_MODE: true/false  (in Main.java)
  true → Skip login, go to dashboard
  false → Require login
```

---

## 📦 Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| JavaFX Controls | 21.0.6 | UI Components |
| JavaFX FXML | 21.0.6 | Layout (XML) |
| MySQL Connector | 8.2.0 | Database Driver |
| HikariCP | 5.1.0 | Connection Pooling |
| BCrypt | 0.10.2 | Password Hashing |
| SLF4J API | 2.0.9 | Logging Interface |
| SLF4J Simple | 2.0.9 | Logging Implementation |
| JUnit Jupiter | 5.12.1 | Testing Framework |

---

## 📈 Performance Optimizations

### Database Optimizations
- ✅ Connection Pooling (HikariCP)
- ✅ Prepared Statements (prevent SQL injection)
- ✅ Caching (Bcrypt configuration)
- ✅ Indexes on FK columns
- ✅ Lazy loading of relationships

### Application Optimizations
- ✅ Only load 10 recent orders (not all)
- ✅ Clock animation every 1 second (not every frame)
- ✅ ObservableList for efficient UI updates
- ✅ Stream API for filtering/sorting

### Code Quality
- ✅ Separation of Concerns (MVC/DAO pattern)
- ✅ Single Responsibility Principle
- ✅ DRY (Don't Repeat Yourself)
- ✅ Proper Exception Handling
- ✅ Input Validation

---

## 🐛 Error Handling

### Authentication Errors
```
Invalid Username    → "User not found"
Wrong Password      → "Invalid password"
Duplicate Username  → "Username already exists"
Duplicate Email     → "Email already registered"
```

### Cart/Order Errors
```
Out of Stock        → "Item no longer in stock"
Insufficient Stock  → "Only X items available"
Invalid Cart        → "Cart contains invalid items"
Empty Cart          → "Cart is empty"
```

### Database Errors
```
Connection Failed   → "Database connection error"
Query Failed        → "Database operation failed"
Data Validation     → "Invalid data provided"
```

---

## 📝 How to Use

### For Customers
1. **Login/Register**: Create account or login
2. **Browse Toys**: View all toys or filter by category
3. **Add to Cart**: Click products to add
4. **Review Cart**: Adjust quantities or remove items
5. **Checkout**: Enter shipping address
6. **Confirm Order**: Review totals (Subtotal + Tax + Shipping)
7. **Order History**: Track your orders

### For Administrators
1. **Login**: Use admin account
2. **Dashboard**: See overview of business metrics
3. **Manage Toys**: Add, edit, delete products
4. **Manage Categories**: Create/modify categories
5. **View Orders**: Monitor all customer orders
6. **View Customers**: See registered users
7. **Generate Reports**: Create sales reports, export to CSV
8. **Monitor Inventory**: Watch for low stock alerts

---

## 🎯 Summary

The **Wonderland Toy Store** is a fully-functional e-commerce application featuring:

✅ **Robust Architecture**: Clean separation between layers (Controllers → Services → DAO → Database)
✅ **Security**: BCrypt password hashing, role-based access control
✅ **Performance**: Connection pooling, efficient queries, optimized UI updates
✅ **User Experience**: Intuitive navigation, real-time updates, responsive design
✅ **Admin Tools**: Comprehensive dashboard, inventory management, sales reporting
✅ **Data Integrity**: Transaction support, validation, error handling

The system is production-ready and scalable for future enhancements such as payment gateway integration, email notifications, and advanced analytics.

---

## 📞 Support & Documentation

- **ADMIN_DASHBOARD_GUIDE.md** - Detailed dashboard documentation
- **Database Schema** - See `wonderland_full_setup.sql`
- **Code Comments** - Inline documentation in all classes
- **Error Logs** - Console output for debugging

---

**Report Generated**: December 23, 2025  
**Version**: 1.0.0  
**Status**: ✅ Complete & Functional

