# Deployment & Setup Guide

## 🚀 Quick Start (5 Minutes)

### Step 1: Update Database (1 minute)
```bash
cd "E:\Intelij Things\WonderlandToyStore"

# Run the SQL script to create price_history table
mysql -u root -p admin < src/main/resources/db/wonderland_full_setup.mysql.txt
```

### Step 2: Verify Database (1 minute)
```sql
-- In MySQL Workbench or mysql client
USE wonderland_toystore;

-- Check if price_history table exists
SHOW TABLES;

-- Verify table structure
DESCRIBE price_history;

-- Should show 6 columns:
-- price_history_id, toy_id, old_price, new_price, changed_by, changed_at
```

### Step 3: Compile & Run (3 minutes)
```bash
# In IDE or terminal
cd "E:\Intelij Things\WonderlandToyStore"

# Clean and compile
./mvnw clean compile

# Run application (in IDE or use Maven)
./mvnw javafx:run
```

### Step 4: Test
1. Login as admin
2. Navigate to "Manage Toys"
3. Edit any toy and change the price
4. Click Save
5. See success message: "✅ Price updated..."

---

## 📋 Full Setup Instructions

### Prerequisites
- ✅ Java 21+ installed
- ✅ MySQL 8.0+ running
- ✅ MySQL root access with password "admin"
- ✅ Maven 3.6+ (or use mvnw wrapper)

### Phase 1: Database Setup

#### 1.1 Verify MySQL is Running
```bash
# Windows Command Prompt
net start MySQL80

# Or via MySQL Client
mysql -u root -p admin -e "SELECT VERSION();"
```

#### 1.2 Run Database Setup Script
```bash
# Navigate to project
cd "E:\Intelij Things\WonderlandToyStore"

# Run the comprehensive setup script
mysql -u root -p admin < src/main/resources/db/wonderland_full_setup.mysql.txt
```

**What this does**:
- Creates/recreates wonderland_toystore database
- Creates all required tables (users, categories, toys, cart, orders, order_items)
- **NEW**: Creates price_history table for audit trail
- Adds sample categories and toys
- Sets up foreign key constraints

#### 1.3 Verify All Tables Created
```bash
mysql -u root -p admin wonderland_toystore -e "SHOW TABLES;"
```

**Expected output**:
```
+---------------------------+
| Tables_in_wonderland_toystore |
+---------------------------+
| cart                      |
| categories                |
| order_items               |
| orders                    |
| price_history             |  ← NEW!
| toys                      |
| users                     |
+---------------------------+
```

#### 1.4 Verify price_history Table Structure
```bash
mysql -u root -p admin wonderland_toystore -e "DESCRIBE price_history;"
```

**Expected output**:
```
+-----------------+------------+------+-----+---------+----------------+
| Field           | Type       | Null | Key | Default | Extra          |
+-----------------+------------+------+-----+---------+----------------+
| price_history_id| int(11)    | NO   | PRI | NULL    | auto_increment |
| toy_id          | int(11)    | NO   | MUL | NULL    |                |
| old_price       | decimal(10,2)| YES  |     | NULL    |                |
| new_price       | decimal(10,2)| NO   |     | NULL    |                |
| changed_by      | int(11)    | YES  | MUL | NULL    |                |
| changed_at      | timestamp  | NO   |     | CURRENT | DEFAULT CURRENT|
+-----------------+------------+------+-----+---------+----------------+
```

### Phase 2: Application Setup

#### 2.1 Verify Database Connection Configuration
**File**: `src/main/java/com/example/wonderlandtoystore/utils/Database.java`

**Check these values**:
```java
private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/wonderland_toystore";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "admin";
private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
```

✅ **Status**: VERIFIED & CORRECT

#### 2.2 Compile Project
```bash
cd "E:\Intelij Things\WonderlandToyStore"

# Using Maven wrapper
./mvnw clean compile

# Or if Maven is installed
mvn clean compile
```

**Expected output**:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXs
```

**If you see errors**:
- Check Java version: `java -version` (should be 21+)
- Check MySQL driver in pom.xml exists
- Run: `./mvnw clean install`

#### 2.3 Run Application
```bash
# Option 1: Using Maven
./mvnw javafx:run

# Option 2: In IntelliJ IDEA
# - Open project
# - Run > Edit Configurations
# - Click "Add Configuration"
# - Choose Application
# - Main class: com.example.wonderlandtoystore.Main
# - Click Run

# Option 3: Create Admin User (if needed)
java -cp src/main/java com.example.wonderlandtoystore.utils.GeneratePasswordHashes
```

### Phase 3: Initial Testing

#### 3.1 Login
1. Start application
2. Login with test credentials:
   - **Admin**: username: `admin` / password: `admin123`
   - **Customer**: username: `customer` / password: `customer123`

#### 3.2 Test Price Update
1. Login as admin
2. Click "Manage Toys"
3. Click "Edit" on first toy
4. Find price field
5. Change price to a test value (e.g., 5000 to 4999)
6. Click "Save"
7. **Expected**: "Toy saved successfully!" message
8. **Verify in database**:
   ```sql
   SELECT * FROM price_history ORDER BY changed_at DESC LIMIT 1;
   ```

#### 3.3 Test Price Detection at Checkout
1. Login as customer
2. Add a product to cart
3. Note current price
4. (In another browser/tab) Login as admin
5. Change that product's price
6. Back to customer, go to checkout
7. **Expected**: Dialog appears asking about price update
8. Click "OK"
9. **Verify**: Price in checkout updated to new value

#### 3.4 Test Order Placement
1. Fill checkout form
2. Click "Place Order"
3. **Expected**: "Order Placed Successfully" message
4. **Verify in database**:
   ```sql
   SELECT * FROM order_items WHERE order_id = (SELECT MAX(order_id) FROM orders);
   ```
   - Should show `price_at_purchase` = current price

---

## 🔍 Post-Deployment Verification

### Checklist
- [ ] Database connection successful (no SQL errors in console)
- [ ] All 7 tables visible in database
- [ ] price_history table has correct structure
- [ ] Admin can edit product prices
- [ ] Price updates appear in price_history table
- [ ] Customer sees price change warning at checkout
- [ ] Order items preserve price_at_purchase
- [ ] Tax and shipping calculations correct (7.5% GST, PKR 250 shipping)
- [ ] Admin dashboard shows current prices
- [ ] No compilation errors
- [ ] No runtime exceptions in console

### Database Verification Queries

**Check product prices**:
```sql
SELECT toy_id, toy_name, price FROM toys LIMIT 5;
```

**Check price history**:
```sql
SELECT 
    ph.toy_id,
    t.toy_name,
    ph.old_price,
    ph.new_price,
    u.full_name as changed_by,
    ph.changed_at
FROM price_history ph
JOIN toys t ON ph.toy_id = t.toy_id
LEFT JOIN users u ON ph.changed_by = u.user_id
ORDER BY ph.changed_at DESC
LIMIT 10;
```

**Check orders with prices**:
```sql
SELECT 
    o.order_id,
    o.created_at,
    oi.toy_id,
    oi.quantity,
    oi.price_at_purchase,
    (oi.quantity * oi.price_at_purchase) as line_total
FROM orders o
JOIN order_items oi ON o.order_id = oi.order_id
ORDER BY o.created_at DESC
LIMIT 10;
```

---

## 🛠️ Troubleshooting

### Issue: "Unknown database 'wonderland_toystore'"
**Solution**:
```bash
mysql -u root -p admin < src/main/resources/db/wonderland_full_setup.mysql.txt
```

### Issue: "Table 'price_history' doesn't exist"
**Solution**: The SQL script wasn't fully executed or price_history table definition wasn't included.
```bash
# Re-run the script
mysql -u root -p admin < src/main/resources/db/wonderland_full_setup.mysql.txt

# Verify
mysql -u root -p admin -e "USE wonderland_toystore; SHOW TABLES;"
```

### Issue: "Access denied for user 'root'@'localhost'"
**Solution**: Wrong password. Update Database.java:
```java
private static final String DB_PASSWORD = "YOUR_ACTUAL_PASSWORD";
```

### Issue: Application won't compile
**Solution**:
```bash
# Clean and rebuild
./mvnw clean install

# Check Java version
java -version  # Should be 21+

# Check pom.xml has mysql-connector-j
./mvnw dependency:tree | grep mysql
```

### Issue: No price change warning at checkout
**Solution**: 
- Ensure MySQL is running
- Verify price_history table exists
- Check that admin actually saved the price change
- Look for console errors in application output

### Issue: Order placed but price_at_purchase is NULL
**Solution**:
- Verify order_items table has price_at_purchase column
- Check CartItem.getPrice() returns value before order placement
- Re-run database setup script

---

## 📦 Files Included in Deployment

**Modified Files** (7 files):
```
src/main/java/com/example/wonderlandtoystore/
├── dao/
│   ├── ToyDAO.java ..................... +2 new methods
│   └── CartDAO.java .................... +1 new method
├── services/
│   ├── ToyService.java ................. +5 new methods
│   └── CartService.java ................ +3 new methods
└── controllers/
    ├── CheckoutController.java ......... Enhanced loadCheckoutData()
    └── AdminManageToysController.java .. Enhanced handleSaveToy()

src/main/resources/db/
└── wonderland_full_setup.mysql.txt .... +price_history table
```

**Documentation Files** (Created):
```
├── PRICE_CHANGES_IMPLEMENTATION.md ...... Complete implementation guide
├── QUICK_START_TESTING.md ............... Quick reference for testing
├── DATABASE_VERIFICATION.md ............ Database connection details
├── CODE_CHANGES_SUMMARY.md ............. All code changes documented
├── VALIDATION_CHECKLIST.md ............ Deployment validation checklist
├── BEFORE_AND_AFTER_EXAMPLES.md ....... Code examples showing improvements
└── DEPLOYMENT_SETUP_GUIDE.md .......... This file
```

---

## 🔒 Security Considerations

### Before Production
1. **Change database password**
   ```java
   // In Database.java
   private static final String DB_PASSWORD = "strong_new_password";
   ```

2. **Use environment variables** (recommended)
   ```java
   String password = System.getenv("DB_PASSWORD");
   ```

3. **Create dedicated database user** (not root)
   ```sql
   CREATE USER 'toystore'@'localhost' IDENTIFIED BY 'strong_password';
   GRANT ALL PRIVILEGES ON wonderland_toystore.* TO 'toystore'@'localhost';
   ```

4. **Enable SSL for remote connections**
   ```
   jdbc:mysql://remote-server:3306/wonderland_toystore?useSSL=true
   ```

---

## 📞 Support & Documentation

**For more details, see**:
- `PRICE_CHANGES_IMPLEMENTATION.md` - Feature overview
- `DATABASE_VERIFICATION.md` - Database schema details
- `CODE_CHANGES_SUMMARY.md` - All code modifications
- `QUICK_START_TESTING.md` - Testing procedures
- `VALIDATION_CHECKLIST.md` - Pre/post deployment checks

**Console Log Examples**:
```
✅ Price updated for toy id=4 from 25647.15 to 22999.99
⚠️  Price change detected for STEM Robot Kit
✅ Cart prices refreshed
✅ Database connection pool initialized successfully
```

---

## ✅ Deployment Checklist

- [ ] MySQL server running and accessible
- [ ] Database setup script executed successfully
- [ ] price_history table created and verified
- [ ] Database.java has correct connection credentials
- [ ] Project compiles without errors
- [ ] Application starts without exceptions
- [ ] Admin can login
- [ ] Admin can edit product prices
- [ ] Price changes save to database
- [ ] Customers see price change warnings
- [ ] Orders preserve prices at time of purchase
- [ ] All tax/shipping calculations correct
- [ ] Console output shows success messages
- [ ] No SQL errors in application logs

**Status**: ✅ Ready for Deployment


