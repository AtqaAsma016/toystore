# 📐 Reports Architecture & Data Flow

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     WONDERLAND TOY STORE                         │
│                   Admin Reports System                           │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    USER INTERFACE LAYER                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  AdminDashboardController               AdminReportsController   │
│  ├─ handleGenerateReport()              ├─ handleGenerateReport()│
│  │  └─> Navigates to Reports            ├─ handleExportCSV()   │
│  └─ Sidebar Integration                 ├─ handleLoadTopProducts│
│                                          ├─ handleLoadCategories│
│  admin_reports.fxml                     └─ handleLoadTrends()  │
│  ├─ Sales Summary Tab                                           │
│  ├─ Top Products Tab                                            │
│  ├─ Category Sales Tab                                          │
│  └─ Monthly Trends Tab                                          │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│                 BUSINESS LOGIC LAYER                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ReportService                                                   │
│  ├─ generateSalesReport(startDate, endDate)                     │
│  ├─ generateMonthlyReport()                                      │
│  ├─ generateYearlyReport()                                       │
│  ├─ getTopSellingProducts(startDate, endDate)                   │
│  ├─ getSalesByCategory(startDate, endDate)                      │
│  └─ getMonthlySalesTrends()                                      │
│                                                                   │
│  Delegates to: ReportDAO                                        │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│               DATA ACCESS LAYER (DAO)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ReportDAO                                                       │
│  ├─ getSalesReportByDateRange(start, end)                       │
│  │   └─> Aggregates orders data with SUM, COUNT, etc.          │
│  │                                                               │
│  ├─ getTopSellingProducts(start, end, limit)                    │
│  │   └─> JOINs order_items, toys, categories                    │
│  │       GROUPs by toy, ORDERs by quantity DESC                 │
│  │                                                               │
│  ├─ getSalesByCategory(start, end)                              │
│  │   └─> JOINs categories with sales                            │
│  │       GROUPs by category                                     │
│  │                                                               │
│  └─ getMonthlySalesTrends()                                      │
│      └─> DATE_FORMAT grouping by month                          │
│          Returns 12-month history                               │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│                   MODEL LAYER                                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  SalesReport                    ProductSalesReport               │
│  ├─ reportDate                  ├─ toyId                         │
│  ├─ totalOrders                 ├─ toyName                       │
│  ├─ deliveredOrders             ├─ categoryName                  │
│  ├─ pendingOrders               ├─ quantitySold                  │
│  ├─ totalRevenue                ├─ totalRevenue                  │
│  ├─ averageOrderValue           └─ price                         │
│  ├─ totalItemsSold                                              │
│  ├─ totalTax                     Formatted getters for:          │
│  └─ totalShipping                ├─ getFormattedRevenue()        │
│                                   └─ getFormattedPrice()         │
│     Formatted getters:                                          │
│     ├─ getFormattedRevenue()                                    │
│     ├─ getFormattedAverageOrder()                               │
│     ├─ getFormattedTax()                                        │
│     └─ getFormattedDate()                                       │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
                            │
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│                   DATABASE LAYER                                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  MySQL Database (wonderland_toystore)                           │
│  │                                                               │
│  ├─ orders table                                                 │
│  │  ├─ order_id (PK)                                             │
│  │  ├─ user_id (FK)                                              │
│  │  ├─ created_at                                                │
│  │  ├─ total, tax, shipping                                      │
│  │  └─ status (PENDING, PROCESSING, SHIPPED, DELIVERED)         │
│  │                                                               │
│  ├─ order_items table                                            │
│  │  ├─ order_item_id (PK)                                        │
│  │  ├─ order_id (FK)                                             │
│  │  ├─ toy_id (FK)                                               │
│  │  ├─ quantity                                                  │
│  │  └─ price_at_purchase                                         │
│  │                                                               │
│  ├─ toys table                                                   │
│  │  ├─ toy_id (PK)                                               │
│  │  ├─ toy_name                                                  │
│  │  ├─ category_id (FK)                                          │
│  │  └─ price                                                     │
│  │                                                               │
│  └─ categories table                                             │
│     ├─ category_id (PK)                                          │
│     └─ category_name                                             │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

---

## Data Flow Diagram

### Sales Summary Report Flow

```
User clicks "Generate" in Sales Summary tab
        │
        ↓
AdminReportsController.handleGenerateReport()
        │
        ├─ Validates date range
        │  ├─ Check if both dates selected
        │  └─ Check if start <= end
        │
        ↓
ReportService.generateSalesReport(start, end)
        │
        ↓
ReportDAO.getSalesReportByDateRange(start, end)
        │
        ├─ SQL Query:
        │  SELECT
        │    COUNT(*) as total_orders,
        │    SUM(CASE WHEN status='DELIVERED') as delivered,
        │    SUM(CASE WHEN status='PENDING') as pending,
        │    SUM(total) as revenue,
        │    SUM(tax), SUM(shipping)
        │  FROM orders
        │  WHERE DATE(created_at) BETWEEN ? AND ?
        │
        ↓
Database executes query
        │
        ↓
ResultSet populated
        │
        ↓
ReportDAO maps to SalesReport object
        │
        ↓
ReportService returns SalesReport
        │
        ↓
AdminReportsController receives SalesReport
        │
        ├─ Extract values
        ├─ Format for display (PKR, 2 decimals)
        ├─ Update 6 summary cards
        └─ Display in TableView
        │
        ↓
User sees: Orders, Revenue, Avg Order, Delivered, Pending, Tax, Shipping
```

### Top Products Report Flow

```
User selects date range and clicks "Load Report"
        │
        ↓
AdminReportsController.handleLoadTopProducts()
        │
        ├─ Validates date range
        │
        ↓
ReportService.getTopSellingProducts(start, end)
        │
        ↓
ReportDAO.getTopSellingProducts(start, end, limit=10)
        │
        ├─ SQL Query:
        │  SELECT t.toy_id, t.toy_name, c.category_name,
        │         SUM(oi.quantity) as qty,
        │         SUM(oi.quantity * oi.price_at_purchase) as revenue
        │  FROM order_items oi
        │  JOIN toys t ON oi.toy_id = t.toy_id
        │  JOIN categories c ON t.category_id = c.category_id
        │  JOIN orders o ON oi.order_id = o.order_id
        │  WHERE DATE(o.created_at) BETWEEN ? AND ?
        │  GROUP BY t.toy_id, t.toy_name, c.category_name
        │  ORDER BY qty DESC
        │  LIMIT 10
        │
        ↓
Database returns List<ProductSalesReport>
        │
        ↓
AdminReportsController receives list
        │
        ├─ Create ObservableList from results
        ├─ Calculate rank numbers (1-10)
        ├─ Populate TableView columns:
        │  ├─ Rank (calculated)
        │  ├─ Product Name
        │  ├─ Category
        │  ├─ Qty Sold
        │  └─ Total Revenue (formatted)
        │
        ↓
User sees ranked list of top 10 products
```

### CSV Export Flow

```
User clicks "📥 Export as CSV"
        │
        ├─ Check if report exists
        │  └─ If not: Show warning
        │
        ↓
FileChooser dialog opens
        │
        ├─ Default name: sales_report_2025-12-23.csv
        ├─ Default extension: *.csv
        └─ User selects location and clicks Save
        │
        ↓
File I/O Operations
        │
        ├─ Create PrintWriter to file
        ├─ Write header: "Sales Report - [DATE]"
        ├─ Loop through report data
        │  └─ Write: Metric,Value pairs
        ├─ Close file
        │
        ↓
Success message displayed
        │
        ↓
User can open file in Excel/Notepad
```

---

## Database Queries

### Query 1: Sales Summary
```sql
SELECT 
  COUNT(*) as total_orders,
  SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered,
  SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending,
  COALESCE(SUM(total), 0) as total_revenue,
  COALESCE(SUM(tax), 0) as total_tax,
  COALESCE(SUM(shipping), 0) as total_shipping
FROM orders
WHERE DATE(created_at) BETWEEN ? AND ?
```

**Time Complexity:** O(n) where n = orders in range
**Index Used:** created_at

### Query 2: Top Products
```sql
SELECT t.toy_id, t.toy_name, c.category_name,
       SUM(oi.quantity) as quantity_sold,
       SUM(oi.quantity * oi.price_at_purchase) as total_revenue,
       t.price
FROM order_items oi
JOIN toys t ON oi.toy_id = t.toy_id
JOIN categories c ON t.category_id = c.category_id
JOIN orders o ON oi.order_id = o.order_id
WHERE DATE(o.created_at) BETWEEN ? AND ?
GROUP BY t.toy_id, t.toy_name, c.category_name, t.price
ORDER BY quantity_sold DESC
LIMIT 10
```

**Time Complexity:** O(n log n) for sorting
**Index Used:** toy_id, category_id, order_id

### Query 3: Sales by Category
```sql
SELECT c.category_id, c.category_name,
       SUM(oi.quantity) as quantity_sold,
       SUM(oi.quantity * oi.price_at_purchase) as total_revenue
FROM order_items oi
JOIN toys t ON oi.toy_id = t.toy_id
JOIN categories c ON t.category_id = c.category_id
JOIN orders o ON oi.order_id = o.order_id
WHERE DATE(o.created_at) BETWEEN ? AND ?
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC
```

**Time Complexity:** O(n log n)
**Index Used:** category_id, order_id

### Query 4: Monthly Trends
```sql
SELECT DATE_FORMAT(o.created_at, '%Y-%m-01') as report_date,
       COUNT(*) as total_orders,
       SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered,
       SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending,
       COALESCE(SUM(o.total), 0) as total_revenue,
       COALESCE(SUM(o.tax), 0) as total_tax,
       COALESCE(SUM(o.shipping), 0) as total_shipping
FROM orders o
WHERE o.created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)
GROUP BY DATE_FORMAT(o.created_at, '%Y-%m-01')
ORDER BY report_date DESC
```

**Time Complexity:** O(n)
**Index Used:** created_at

---

## Class Relationships

```
AdminReportsController
├── uses → ReportService
│   ├── uses → ReportDAO
│   │   ├── reads → orders table
│   │   ├── reads → order_items table
│   │   ├── reads → toys table
│   │   └── reads → categories table
│   │
│   └── instantiates → SalesReport
│       └── instantiates → ProductSalesReport
│
├── displays → TableView<ProductSalesReport>
├── displays → TableView<SalesReport>
├── exports → CSV files
└── navigates → AdminDashboardController

AdminDashboardController
└── navigates → AdminReportsController
    └── returns to AdminDashboardController
```

---

## State Management

### Report State Flow

```
No Report
    │
    ├─ User selects dates
    ↓
Report Generated
    │
    ├─ Data loaded in memory
    ├─ Tables populated
    ├─ Summary cards updated
    │
    ├─ User can Export
    │   └─ CSV file created
    │
    ├─ User can Change Dates
    │   └─ Back to date selection
    │
    └─ User can Leave Page
        └─ Report data cleared
```

---

## Performance Characteristics

| Operation | Time | Space |
|-----------|------|-------|
| Generate Sales Report | <1s | O(1) - single row result |
| Load Top 10 Products | <2s | O(10) - 10 product records |
| Load Categories | <1s | O(k) - k categories |
| Load 12-Month Trends | <2s | O(12) - 12 month records |
| Export to CSV | <1s | O(n) - file size |

---

## Error Handling Strategy

```
User Action
    │
    ├─ Input Validation
    │   ├─ Check dates selected
    │   ├─ Check start <= end
    │   └─ Show warning if invalid
    │
    ├─ Database Query
    │   ├─ Try-catch SQL exceptions
    │   ├─ Log stack trace
    │   └─ Show user-friendly error
    │
    ├─ Data Processing
    │   ├─ Null checks
    │   ├─ Empty result handling
    │   └─ Default to 0 if no data
    │
    └─ File Operations
        ├─ Check if report exists
        ├─ Try-catch IOException
        ├─ Show save dialog
        └─ Confirm file saved
```

---

## Future Scalability

### If Reports Grow Large:
1. **Pagination:** Load 50 rows at a time
2. **Caching:** Cache report results for 5 minutes
3. **Async Loading:** Load in background thread
4. **Database Views:** Create materialized views for common reports
5. **Data Archiving:** Archive old order data to separate table

### If New Reports Added:
1. Extend `ReportDAO` with new query methods
2. Extend `ReportService` with new report generators
3. Create new models as needed
4. Add new tabs to `admin_reports.fxml`
5. Add handlers to `AdminReportsController`

---

## Integration Points

```
Admin Dashboard
    └─ "📊 View Reports" button
        └─ Navigates to Reports Page
            ├─ Sales Summary
            ├─ Top Products
            ├─ Category Sales
            └─ Monthly Trends
                │
                └─ Returns to Dashboard
                    └─ Back in Sidebar
```

This architecture ensures:
- ✅ Separation of concerns
- ✅ Easy testing
- ✅ Scalability
- ✅ Maintainability
- ✅ Performance

