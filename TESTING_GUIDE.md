# 🧪 Testing Guide - UI Responsiveness & Reports

## Pre-Testing Checklist

- [ ] Project compiles successfully with `mvn clean compile`
- [ ] Database is running (XAMPP MySQL)
- [ ] Database `wonderland_toystore` exists with tables
- [ ] Application starts without errors
- [ ] Admin account exists and can login

---

## Part 1: UI Responsiveness Testing

### Objective
Verify that the UI no longer breaks when performing actions and that it adapts properly to window resizing.

### Test 1.1: Window Resizing
**Steps:**
1. Start the application
2. Login (or use guest mode)
3. Resize the window by dragging edges
4. Make it smaller, then larger
5. Try portrait and landscape orientations

**Expected Result:**
- ✅ Content adapts smoothly
- ✅ No overlapping elements
- ✅ Scrollbars appear when needed
- ✅ Buttons and text remain readable
- ✅ Layout does NOT break or distort

### Test 1.2: Navigation Doesn't Break UI
**Steps:**
1. On dashboard, click different menu items
2. Click "🛍️ Shop"
3. Click "📦 My Orders"
4. Click "🛒 Cart"
5. Click back to "🏠 Home"

**Expected Result:**
- ✅ Each page loads without breaking layout
- ✅ Window stays same size (doesn't jump)
- ✅ Content properly centered and aligned
- ✅ No need to maximize window to see content

### Test 1.3: Maximize/Minimize
**Steps:**
1. Maximize the window
2. Perform actions (click buttons)
3. Minimize the window
4. Restore it to medium size

**Expected Result:**
- ✅ All sizes work properly
- ✅ Content responsive at all sizes
- ✅ Minimum size (1000x700) enforced

### Test 1.4: ScrollPane Functionality
**Steps:**
1. Go to admin dashboard
2. Look for long tables/content
3. Try scrolling with mouse wheel or scrollbar
4. Resize window to smaller size

**Expected Result:**
- ✅ Scrollbars appear when content overflows
- ✅ Scrolling works smoothly
- ✅ Content doesn't distort when scrolling
- ✅ Headers/footers stay visible as appropriate

### Test 1.5: Responsive Grid Layouts
**Steps:**
1. View admin dashboard with stat cards
2. Resize window from wide to narrow
3. Check different window widths

**Expected Result:**
- ✅ Cards arrange properly
- ✅ No content overflow
- ✅ Cards stay readable at all sizes
- ✅ Spacing remains consistent

---

## Part 2: Report Functionality Testing

### Objective
Verify all report features work correctly and data displays accurately.

### Test 2.1: Navigation to Reports
**Steps:**
1. Login as admin user
2. Look at left sidebar
3. Under "REPORTS" section, click "📊 View Reports"

**Expected Result:**
- ✅ Reports page loads successfully
- ✅ Page title shows "Sales Reports"
- ✅ 4 tabs visible: Sales Summary, Top Products, Categories, Trends
- ✅ Layout displays properly

### Test 2.2: Sales Summary Tab

#### Test 2.2.1: Generate Report with Custom Date Range
**Steps:**
1. Click "Sales Summary" tab
2. Set "From" date to beginning of current month
3. Set "To" date to today
4. Click "Generate" button
5. Wait for report to load

**Expected Result:**
- ✅ Summary cards populate with numbers
- ✅ Numbers make sense (revenue ≥ 0, orders ≥ 0)
- ✅ Average Order Value = Total Revenue ÷ Orders
- ✅ Delivered + Pending ≤ Total Orders
- ✅ All labels display: Orders, Revenue, Avg Order, Delivered, Pending, Tax, Shipping

#### Test 2.2.2: Quick Filter Buttons
**Steps:**
1. Click "This Month" button
2. Verify numbers update
3. Click "Last 30 Days" button
4. Verify numbers update
5. Click "This Year" button
6. Verify numbers update

**Expected Result:**
- ✅ Each button updates the report instantly
- ✅ Numbers change appropriately based on timeframe
- ✅ Dates in pickers update correctly

#### Test 2.2.3: CSV Export
**Steps:**
1. Generate any report
2. Click "📥 Export as CSV" button
3. Choose a save location
4. Save the file with default name
5. Open the CSV file in Notepad or Excel

**Expected Result:**
- ✅ File dialog opens
- ✅ File saves successfully
- ✅ CSV contains:
  - "Sales Report - [DATE]" header
  - All metrics labeled with values
  - Proper formatting
- ✅ Can open in Excel successfully

### Test 2.3: Top Selling Products Tab

#### Test 2.3.1: Load Products Report
**Steps:**
1. Click "Top Selling Products" tab
2. Verify default dates are set
3. Click "Load Report" button
4. Wait for table to populate

**Expected Result:**
- ✅ Table shows products (or "no data" message if none)
- ✅ Products ranked 1-10
- ✅ Columns display: Rank, Product Name, Category, Qty Sold, Revenue
- ✅ Products ranked by highest quantity sold first
- ✅ Table scrollable if many products

#### Test 2.3.2: Custom Date Range
**Steps:**
1. Change date range to last 90 days
2. Click "Load Report"
3. Compare results to previous load

**Expected Result:**
- ✅ Different products may appear
- ✅ Quantities and revenues may differ
- ✅ Rankings change based on data

#### Test 2.3.3: Products CSV Export
**Steps:**
1. Load the products report
2. Click "📥 Export Products CSV"
3. Save the file

**Expected Result:**
- ✅ File saves with proper format
- ✅ CSV contains:
  - "Top Selling Products Report" header
  - Column headers: Rank, Product Name, Category, Qty Sold, Revenue
  - All products with values
- ✅ Opens correctly in Excel

### Test 2.4: Sales by Category Tab

#### Test 2.4.1: Load Category Report
**Steps:**
1. Click "Sales by Category" tab
2. Click "Load Report" button
3. Observe results

**Expected Result:**
- ✅ Table shows categories
- ✅ Columns display: Category, Qty Sold, Revenue
- ✅ Data sums correctly
- ✅ Highest revenue categories listed

#### Test 2.4.2: Category Totals Verification
**Steps:**
1. Load category report
2. Sum all "Total Revenue" values
3. Compare to "Total Revenue" in Sales Summary

**Expected Result:**
- ✅ Category revenues sum to approximately same as summary
  (may differ due to different date ranges)

#### Test 2.4.3: Categories CSV Export
**Steps:**
1. Load category report
2. Click "📥 Export Categories CSV"
3. Save and verify

**Expected Result:**
- ✅ CSV format correct
- ✅ All categories included
- ✅ Totals displayed

### Test 2.5: Monthly Trends Tab

#### Test 2.5.1: Load Trends
**Steps:**
1. Click "Monthly Trends" tab
2. Verify result message shows loading
3. Wait for data
4. Observe table

**Expected Result:**
- ✅ Table shows 12 months of data
- ✅ Most recent month first
- ✅ Columns show: Month, Orders, Delivered, Pending, Revenue, Avg Value
- ✅ Months go back 12 months
- ✅ Data makes sense (e.g., Delivered ≤ Total Orders)

#### Test 2.5.2: Trends Verification
**Steps:**
1. Load trends
2. Look for seasonal patterns
3. Verify recent months have data

**Expected Result:**
- ✅ Recent months show reasonable data
- ✅ Older months show 0 or data if available
- ✅ Can identify trends visually

#### Test 2.5.3: Trends CSV Export
**Steps:**
1. Click "📥 Export Trends CSV"
2. Save file

**Expected Result:**
- ✅ CSV contains all 12 months
- ✅ Format proper
- ✅ All data rows included

### Test 2.6: Report Data Accuracy

**Steps:**
1. Generate Sales Summary for "This Month"
2. Note the total orders count
3. Go to admin_view_orders.fxml (View Orders page)
4. Count orders with current month's date
5. Compare numbers

**Expected Result:**
- ✅ Numbers match (or very close)
- ✅ Report accurately reflects database data
- ✅ Filters working properly

---

## Part 3: Integration Testing

### Test 3.1: Navigation Flow
**Steps:**
1. Login as admin
2. Click "📊 View Reports" from sidebar
3. Generate a report
4. Click "← Back to Dashboard"
5. Verify you're back on admin dashboard
6. Click "📊 View Reports" again

**Expected Result:**
- ✅ Navigation works both ways
- ✅ No errors or broken states
- ✅ State resets properly on revisit

### Test 3.2: Session Persistence
**Steps:**
1. Go to reports page
2. Generate a report
3. Click logout
4. Log back in
5. Go to reports page

**Expected Result:**
- ✅ Session properly ended
- ✅ Can login again
- ✅ Reports page accessible after login
- ✅ Previous report data cleared

### Test 3.3: Multiple Admins (if available)
**Steps:**
1. Login as Admin A
2. Generate a report
3. Logout
4. Login as Admin B
5. Go to reports page

**Expected Result:**
- ✅ Each admin can access reports
- ✅ No data leakage between users
- ✅ Both sessions work independently

---

## Part 4: Edge Cases & Error Handling

### Test 4.1: Invalid Date Ranges
**Steps:**
1. Go to Sales Summary
2. Set "From" date AFTER "To" date
3. Click "Generate"

**Expected Result:**
- ✅ Error message: "Start date must be before end date"
- ✅ No error in application
- ✅ Graceful error handling

### Test 4.2: No Data in Range
**Steps:**
1. Select a date range with no orders (far past or future)
2. Click "Generate"

**Expected Result:**
- ✅ All values show 0 or N/A
- ✅ No errors
- ✅ Report displays cleanly

### Test 4.3: Export Without Report
**Steps:**
1. Go to any export button
2. Click without generating a report first

**Expected Result:**
- ✅ Warning message: "Please generate a report first"
- ✅ No export dialog opens
- ✅ Helpful error message shown

### Test 4.4: Large Date Ranges
**Steps:**
1. Select a 2+ year date range
2. Click "Generate"
3. Wait for loading

**Expected Result:**
- ✅ Report generates (may take a moment)
- ✅ All data displays
- ✅ No freezing or hangs
- ✅ Scrollable if many results

### Test 4.5: Special Characters in Export
**Steps:**
1. Generate report
2. Export to CSV
3. Try opening in Excel
4. Check for special characters (é, ñ, etc. if in data)

**Expected Result:**
- ✅ CSV opens correctly
- ✅ Special characters display properly
- ✅ No encoding issues

---

## Part 5: Performance Testing

### Test 5.1: Report Generation Time
**Steps:**
1. Start timer
2. Click "Generate Report"
3. Stop timer when complete

**Expected Result:**
- ✅ Report generates in < 2 seconds
- ✅ No UI freezing during load
- ✅ Responsive (can click other buttons)

### Test 5.2: CSV Export Performance
**Steps:**
1. Generate report
2. Time the export process

**Expected Result:**
- ✅ Export completes in < 1 second
- ✅ File saves without issues

### Test 5.3: Table Rendering with Many Rows
**Steps:**
1. Generate top products report for 2+ years
2. Table may show large dataset

**Expected Result:**
- ✅ Table displays smoothly
- ✅ Scrolling is responsive
- ✅ No lag when sorting

---

## Test Results Template

Use this template to document your testing:

```
Test Date: ________________
Tester Name: ______________
Application Version: _______

RESPONSIVENESS TESTS:
[ ] Window Resizing - PASS/FAIL
[ ] Navigation - PASS/FAIL
[ ] Maximize/Minimize - PASS/FAIL
[ ] ScrollPane - PASS/FAIL
[ ] Grid Layouts - PASS/FAIL

REPORT TESTS:
[ ] Navigation to Reports - PASS/FAIL
[ ] Sales Summary Generation - PASS/FAIL
[ ] Quick Filters - PASS/FAIL
[ ] Summary Export - PASS/FAIL
[ ] Top Products Load - PASS/FAIL
[ ] Products Export - PASS/FAIL
[ ] Category Load - PASS/FAIL
[ ] Category Export - PASS/FAIL
[ ] Trends Load - PASS/FAIL
[ ] Trends Export - PASS/FAIL

INTEGRATION TESTS:
[ ] Navigation Flow - PASS/FAIL
[ ] Session Persistence - PASS/FAIL

EDGE CASES:
[ ] Invalid Dates - PASS/FAIL
[ ] No Data Range - PASS/FAIL
[ ] Export Without Report - PASS/FAIL
[ ] Large Date Range - PASS/FAIL

PERFORMANCE:
[ ] Report Generation Speed - PASS/FAIL
[ ] Export Speed - PASS/FAIL
[ ] Large Dataset Handling - PASS/FAIL

ISSUES FOUND:
1. ________________
2. ________________
3. ________________

NOTES:
_______________________
_______________________
```

---

## Continuous Integration

After each code change:
1. Run `mvn clean compile` - should succeed
2. Run all UI tests above
3. Verify no regressions
4. Document any issues

---

## Sign-Off

**Testing Complete:** _______________

**All Tests Passed:** [ ] Yes [ ] No

**Issues Found:** [ ] None [ ] See Details Above

**Approved for Use:** [ ] Yes [ ] No (explain)

**Tested By:** ____________________

**Date:** ____________________

