# Quick Start - Price Changes Testing

## Database Setup (First Time)

Run this to update your database with the price_history table:

```bash
cd "E:\Intelij Things\WonderlandToyStore"
mysql -u root -p admin < src/main/resources/db/wonderland_full_setup.mysql.txt
```

**Verify in MySQL Workbench**:
```sql
USE wonderland_toystore;
SHOW TABLES;  -- Should show: categories, users, toys, cart, orders, order_items, price_history
DESCRIBE price_history;  -- Verify columns exist
```

---

## Admin - Change a Product Price

### Steps:
1. **Login** → Use admin credentials
2. **Navigation** → Click "Manage Toys"
3. **Edit Product** → Find a toy, click "Edit"
4. **Change Price** → Modify the price field (e.g., 25000 → 20000)
5. **Save** → Click Save button

### Expected Results:
- See message: "Toy saved successfully!"
- Form closes automatically
- Console shows: `✅ Price updated for toy id=X from 25000 to 20000`

### Verify in Database:
```sql
SELECT * FROM price_history 
WHERE toy_id = 4 
ORDER BY changed_at DESC 
LIMIT 1;

-- Should show:
-- old_price: 25647.15
-- new_price: 20000.00
-- changed_by: 1 (admin user_id)
```

---

## Customer - Buy Product with Price Change

### Test Scenario:
1. **Add to Cart** → Customer adds "STEM Robot Kit" (Current: PKR 25,647.15)
2. **Admin Changes Price** → Admin changes it to PKR 22,999.99
3. **Go to Checkout** → Customer clicks "Proceed to Checkout"

### Expected Behavior:
- **Dialog appears**: "⚠️ Price changes detected: STEM Robot Kit"
- **Options**: "Cancel" or "OK (Update to current prices)"
- **If OK**: Cart updates to PKR 22,999.99
- **Subtotal recalculates**: New total displayed
- **Tax & Shipping**: Recalculated based on new subtotal

### After Order:
```sql
-- Verify order saved with current price
SELECT oi.*, o.total 
FROM order_items oi
JOIN orders o ON oi.order_id = o.order_id
WHERE oi.toy_id = 4
ORDER BY o.created_at DESC
LIMIT 1;

-- price_at_purchase should be: 22999.99
```

---

## Key Files to Know

| File | What It Does |
|------|------------|
| `ToyDAO.java` | Saves price changes to database |
| `CartService.java` | Detects price changes before checkout |
| `CheckoutController.java` | Shows price change warning |
| `AdminManageToysController.java` | Admin interface to edit prices |
| `price_history` table | Stores audit trail of all price changes |

---

## Console Log Examples

### Successful Price Update:
```
✅ Price updated for toy id=4 from 25647.15 to 22999.99
✅ Price change recorded: 25647.15 → 22999.99
```

### Price Change Detected During Checkout:
```
⚠️ Price change detected for STEM Robot Kit
✅ Cart prices refreshed
```

### Old Prices Preserved in Orders:
```
[Order placed with price_at_purchase = 22999.99]
```

---

## Database Configuration Check

**File**: `Database.java`

```java
DB_URL = "jdbc:mysql://127.0.0.1:3306/wonderland_toystore"  ✓
DB_USER = "root"                                              ✓
DB_PASSWORD = "admin"                                         ✓
DB_DRIVER = "com.mysql.cj.jdbc.Driver"                       ✓
```

✅ **All credentials verified and configured**

---

## Troubleshooting

### Q: Price change not saving to database
**A**: Check console for SQL errors. Verify price_history table was created.

### Q: Price change dialog not appearing at checkout
**A**: Make sure product price was changed BEFORE customer proceeds to checkout.

### Q: Cart total incorrect
**A**: Verify CartService.calculateTotal() uses updated prices.

### Q: Database connection error
**A**: Check MySQL is running and credentials match in Database.java

---

## Summary of Changes

✅ **Database**: Added `price_history` table with audit trail  
✅ **Backend**: ToyDAO, ToyService can now update and track prices  
✅ **Cart**: Detects and refreshes prices before checkout  
✅ **Checkout**: Warns customers of price changes  
✅ **Admin**: Can edit product prices with history recording  
✅ **Orders**: Preserves original price at time of purchase  

**Status**: ✅ Ready for testing


