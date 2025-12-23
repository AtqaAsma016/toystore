# Admin Dashboard - Complete Guide

## Overview
The **AdminDashboardController** is the main controller for the Wonderland Toy Store's administrator interface. It provides a comprehensive dashboard that displays key business metrics, recent orders, and inventory alerts.

---

## Class Structure

### Package & Imports
```
Package: com.example.wonderlandtoystore.controllers
```

**Key Dependencies:**
- `OrderService` - Handles order-related operations
- `ToyService` - Manages toy/inventory operations
- `UserDAO` - Database access for user information
- `SceneManager` - Navigation between screens
- JavaFX Libraries - UI components

---

## Main Components

### 1. **UI Fields (FXML Annotations)**

#### Header Section
- `adminLabel` - Displays the current admin's full name
- `systemTimeLabel` - Shows real-time system clock
- `lowStockButton` - Button showing count of low stock items

#### Statistics Cards (Display Key Metrics)
| Label | Shows |
|-------|-------|
| `totalOrdersLabel` | Total number of orders |
| `pendingOrdersLabel` | Orders awaiting processing |
| `totalRevenueLabel` | Total revenue generated |
| `totalCustomersLabel` | Number of registered customers |
| `totalToysLabel` | Total toys in inventory |
| `lowStockLabel` | Count of low stock items |
| `outOfStockLabel` | Count of out of stock items |
| `totalCategoriesLabel` | Number of toy categories |

#### Recent Orders Table
Displays the 10 most recent orders with these columns:
- `orderIdColumn` - Order ID (e.g., #1001)
- `orderDateColumn` - Date order was placed
- `customerColumn` - Customer's full name
- `itemsColumn` - Number of items in order
- `totalColumn` - Total order amount (formatted)
- `statusColumn` - Current order status

#### Low Stock Alerts Table
Displays toys with low inventory with these columns:
- `toyIdColumn` - Toy ID
- `toyNameColumn` - Name of the toy
- `categoryColumn` - Toy category
- `stockColumn` - Current stock quantity
- `priceColumn` - Toy price (formatted)
- `noLowStockLabel` - Message shown when no items are low on stock

### 2. **Service Objects**
```java
private final OrderService orderService;      // For order operations
private final ToyService toyService;          // For inventory operations
private final UserDAO userDAO;                // For user lookups
private User currentAdmin;                    // Logged-in admin user
private Timeline clockTimeline;               // Real-time clock animation
```

---

## Flow Diagram

```
┌─────────────────────────────────────────┐
│   Admin Logs In Successfully            │
│   SceneManager loads admin_dashboard    │
└──────────────┬──────────────────────────┘
               │
               ▼
┌──────────────────────────────────────────┐
│  Controller initialize() method          │
│  (called automatically by JavaFX)        │
└──────────────┬───────────────────────────┘
               │
        ┌──────┴──────────┬──────────────┬─────────────┐
        │                 │              │             │
        ▼                 ▼              ▼             ▼
    Check Admin     setupTables()   loadDashboard  startClock()
    Permissions      Configure      Data()        (Real-time)
                     Table Columns  │
                        │           │
                        │      ┌────┴──────────┬──────────────┐
                        │      │               │              │
                        │      ▼               ▼              ▼
                        │   loadStatistics  loadRecent     loadLowStock
                        │   (8 metrics)     Orders(10)     Alerts
                        │
                        └──► Bind Data to UI
                             Display Dashboard
```

---

## Detailed Method Explanations

### **1. Constructor**
```java
public AdminDashboardController()
```
- Initializes three service objects
- Called before `initialize()` method
- Prepares dependencies for dashboard operations

---

### **2. initialize() Method** (Entry Point)
```java
@FXML
private void initialize()
```

**Flow:**
1. Retrieves the current logged-in admin from `SceneManager`
2. Verifies user is an admin (security check)
3. Sets admin name in the header label
4. Calls `setupTables()` - configures table column bindings
5. Calls `loadDashboardData()` - populates all statistics
6. Calls `startClock()` - starts the real-time clock
7. If not admin: shows error alert and logs out

---

### **3. setupTables() Method**
```java
private void setupTables()
```

**Purpose:** Configure how data displays in table cells

**Recent Orders Table Setup:**
- **Order ID**: Prefixes with "#" symbol (e.g., "#1001")
- **Order Date**: Formats the date nicely
- **Customer Name**: Looks up user ID to get customer's full name
- **Items Count**: Shows total number of items
- **Total**: Displays formatted price (e.g., "$19.99")
- **Status**: Shows order status (Pending, Completed, etc.)

**Low Stock Table Setup:**
- **Toy ID**: Simple numeric display
- **Toy Name**: Displays toy's name
- **Category**: Shows the toy's category
- **Stock**: Shows current quantity
- **Price**: Displays formatted price

---

### **4. loadDashboardData() Method**
```java
private void loadDashboardData()
```

**Master method** that calls three sub-methods:
1. `loadStatistics()` - Calculate and display metrics
2. `loadRecentOrders()` - Load recent 10 orders
3. `loadLowStockAlerts()` - Load inventory warnings

---

### **5. loadStatistics() Method**
```java
private void loadStatistics()
```

**Retrieves and displays 8 key metrics:**

| Metric | How It's Calculated |
|--------|-------------------|
| **Total Orders** | Count from OrderService.getOrderStatistics() |
| **Pending Orders** | Count from OrderService.getOrderStatistics() |
| **Total Revenue** | Sum from OrderService (formatted with currency) |
| **Total Customers** | userDAO.getAllCustomers().size() |
| **Total Toys** | toyService.getAllToys().size() |
| **Low Stock Items** | toyService.getLowStockToys().size() |
| **Out of Stock Items** | toyService.getOutOfStockToys().size() |
| **Total Categories** | toyService.getAllCategories().size() |

**Also Updates:**
- Low Stock Button Text: Shows count like "⚠️ Low Stock Alerts (5)"

---

### **6. loadRecentOrders() Method**
```java
private void loadRecentOrders()
```

**Process:**
1. Fetches ALL orders from database
2. Takes only the first 10 (most recent)
3. Converts to ObservableList (JavaFX binding)
4. Displays in recentOrdersTable

---

### **7. loadLowStockAlerts() Method**
```java
private void loadLowStockAlerts()
```

**Logic:**
```
If no low stock items:
    ├─ Hide the table
    └─ Show "No low stock items" message

If low stock items exist:
    ├─ Show the table
    ├─ Hide the message
    └─ Populate table with low stock toys
```

**Purpose:** Warns admins about inventory that needs replenishment

---

### **8. startClock() Method**
```java
private void startClock()
```

**Creates a real-time clock:**
1. Uses JavaFX `Timeline` animation
2. Updates every 1 second (Duration.seconds(1))
3. Formats time as: "Dec 23, 2025 14:30:45"
4. Sets `INDEFINITE` cycle count (runs continuously)
5. Automatically stopped when admin logs out

---

## Navigation Handlers

All navigation methods use `SceneManager` to switch between different admin screens:

| Method | Target Screen | Purpose |
|--------|---------------|---------|
| `handleDashboard()` | (Already here) | No action needed |
| `handleManageToys()` | admin_manage_toys.fxml | Add/Edit/Delete toys |
| `handleManageCategories()` | admin_manage_categories.fxml | Manage toy categories |
| `handleViewOrders()` | admin_view_orders.fxml | View all orders |
| `handleViewCustomers()` | admin_view_customers.fxml | View all customers |
| `handleLowStock()` | Shows info alert | Displays low stock guidance |

---

## Quick Action Handlers

| Method | Action |
|--------|--------|
| `handleAddToy()` | Redirects to Manage Toys screen |
| `handleAddCategory()` | Redirects to Manage Categories screen |
| `handleGenerateReport()` | Opens admin_reports.fxml (Sales Reports) |
| `handleRefresh()` | Reloads all dashboard data + shows success message |
| `handleLogout()` | Stops the clock and logs out the admin |

---

## Dashboard Display Layout

```
┌─────────────────────────────────────────────────────┐
│  Welcome, [Admin Name]    |    Dec 23, 2025 14:30:45 │
├─────────────────────────────────────────────────────┤
│                                                       │
│  STATISTICS CARDS (8 metrics in a grid):           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐          │
│  │  Orders  │  │ Pending  │  │ Revenue  │          │
│  │   1,245  │  │   234    │  │ $45,678  │          │
│  └──────────┘  └──────────┘  └──────────┘          │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐          │
│  │Customers │  │  Toys    │  │Low Stock │          │
│  │   567    │  │   2,340  │  │    12    │          │
│  └──────────┘  └──────────┘  └──────────┘          │
│  ┌──────────┐  ┌──────────┐                         │
│  │Out Stock │  │Categories│                         │
│  │    34    │  │    8     │                         │
│  └──────────┘  └──────────┘                         │
├─────────────────────────────────────────────────────┤
│                                                       │
│  RECENT ORDERS (Last 10):                          │
│  ┌─────────────────────────────────────────────┐  │
│  │ ID  │ Date      │ Customer  │ Items │ Total  │  │
│  ├─────────────────────────────────────────────┤  │
│  │#1250│12/23/2025│ John Doe  │  3    │ $89.99 │  │
│  │#1249│12/23/2025│ Jane Smith│  2    │ $45.50 │  │
│  │ ... │  ...     │  ...      │ ...   │  ...   │  │
│  └─────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────┤
│                                                       │
│  ⚠️ LOW STOCK ALERTS (12 items):                    │
│  ┌─────────────────────────────────────────────┐  │
│  │ ID │ Toy Name    │ Category │ Stock │ Price │  │
│  ├─────────────────────────────────────────────┤  │
│  │101 │Puzzle Game  │Puzzles   │  5    │$12.99 │  │
│  │102 │Action Doll  │Action    │  3    │$18.50 │  │
│  │ ...│  ...        │  ...     │ ...   │ ...   │  │
│  └─────────────────────────────────────────────┘  │
│                                                       │
└─────────────────────────────────────────────────────┘
```

---

## User Interactions

### Primary Actions:
1. **View Dashboard Data** - Auto-loaded on login
2. **Refresh Dashboard** - Click refresh button
3. **Navigate to Other Screens** - Use navigation buttons
4. **Monitor Inventory** - Check low stock alerts
5. **Logout** - Exit admin panel

### Secondary Actions:
1. **Quick Add Toy** - Fast navigation to toy management
2. **Quick Add Category** - Fast navigation to category management
3. **Generate Reports** - Access sales reports
4. **Monitor Orders** - View recent orders in real-time

---

## Key Features

✅ **Real-time Updates** - Clock updates every second  
✅ **Security** - Admin verification on load  
✅ **Responsive Tables** - JavaFX table binding  
✅ **Low Stock Alerts** - Automatic inventory warnings  
✅ **Quick Navigation** - Easy access to other admin screens  
✅ **Formatted Data** - Currency and date formatting  
✅ **Dynamic Content** - Hide/show tables based on data  

---

## Technical Notes

### Data Binding
- Uses `SimpleStringProperty` for table cell values
- Uses `FXCollections.observableArrayList()` for table data
- Two-way binding between data models and UI

### Performance
- Only loads 10 most recent orders (not all)
- Statistics are calculated server-side (via services)
- Clock animation optimized with 1-second intervals

### Error Handling
- Authorization check before dashboard load
- Null checks for user lookups (returns "Unknown" if not found)
- Alert dialogs for user feedback

---

## Summary

The **AdminDashboardController** is the heart of the admin interface, providing:
- 📊 Real-time business metrics
- 📋 Recent order overview
- ⚠️ Inventory management alerts
- 🗺️ Quick navigation to admin tools
- 🔒 Security & authorization checks

It acts as a central hub where administrators can monitor the store's operations and quickly access management tools.

