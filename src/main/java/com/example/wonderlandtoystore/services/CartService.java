package com.example.wonderlandtoystore.services;

import com.example.wonderlandtoystore.dao.CartDAO;
import com.example.wonderlandtoystore.dao.ToyDAO;
import com.example.wonderlandtoystore.models.CartItem;
import com.example.wonderlandtoystore.models.Toy;
import com.example.wonderlandtoystore.utils.Database;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service for shopping cart operations with UPDATED PRICING calculations.
 *
 * PRICING CONSTANTS (Updated December 2025):
 * - Tax Rate: 7.5% GST
 * - Free Shipping Threshold: PKR 10,000 (changed from 14,250)
 * - Standard Shipping: PKR 250 (changed from 1,707.15)
 */
public class CartService {
    private final CartDAO cartDAO;
    private final ToyDAO toyDAO;

    // ✅ UPDATED PRICING CONSTANTS
    private static final BigDecimal TAX_RATE = new BigDecimal("0.075"); // 7.5% GST
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("10000.00"); // PKR 10,000
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("250.00"); // PKR 250

    public CartService() {
        this.cartDAO = new CartDAO();
        this.toyDAO = new ToyDAO();
    }

    /**
     * Adds a toy to the cart.
     */
    public boolean addToCart(int userId, int toyId, int quantity) {
        if (quantity <= 0) {
            System.err.println("Add to cart failed: Invalid quantity");
            return false;
        }

        Toy toy = toyDAO.findById(toyId);
        if (toy == null) {
            System.err.println("Add to cart failed: Toy not found (id=" + toyId + ")");
            return false;
        }

        if (toy.getStockQuantity() < quantity) {
            System.err.println("Add to cart failed: Insufficient stock for toy id=" + toyId);
            return false;
        }

        CartItem cartItem = new CartItem(userId, toyId, quantity);
        boolean result = cartDAO.addToCart(cartItem);

        if (!result) {
            boolean dbOk = Database.getInstance().testConnection();
            if (!dbOk) {
                System.err.println("Add to cart failed: Database connection issue detected.");
            } else {
                boolean already = cartDAO.isInCart(userId, toyId);
                if (already) {
                    System.err.println("Add to cart failed: Item appears to already be in cart (but update failed).");
                } else {
                    System.err.println("Add to cart failed: Unknown database error.");
                }
            }
        }
        return result;
    }

    public List<CartItem> getCartItems(int userId) {
        return cartDAO.getCartItems(userId);
    }

    public boolean updateQuantity(int cartId, int quantity) {
        return cartDAO.updateQuantity(cartId, quantity);
    }

    public boolean removeFromCart(int cartId) {
        return cartDAO.removeFromCart(cartId);
    }

    public boolean clearCart(int userId) {
        return cartDAO.clearCart(userId);
    }

    /**
     * Calculates subtotal from cart items.
     */
    public BigDecimal calculateSubtotal(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem item : items) {
            subtotal = subtotal.add(item.getSubtotal());
        }

        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates tax (7.5% of subtotal).
     */
    public BigDecimal calculateTax(BigDecimal subtotal) {
        return subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates shipping cost.
     * FREE if subtotal >= PKR 10,000
     * PKR 250 otherwise
     */
    public BigDecimal calculateShipping(BigDecimal subtotal) {
        if (subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return STANDARD_SHIPPING;
    }

    /**
     * Calculates total (subtotal + tax + shipping).
     */
    public BigDecimal calculateTotal(BigDecimal subtotal, BigDecimal tax, BigDecimal shipping) {
        return subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Gets complete cart summary with all calculations.
     */
    public CartSummary getCartSummary(int userId) {
        BigDecimal subtotal = calculateSubtotal(userId);
        BigDecimal tax = calculateTax(subtotal);
        BigDecimal shipping = calculateShipping(subtotal);
        BigDecimal total = calculateTotal(subtotal, tax, shipping);

        int itemCount = cartDAO.getCartItemCount(userId);

        return new CartSummary(subtotal, tax, shipping, total, itemCount);
    }

    /**
     * Validates cart before checkout.
     */
    public ValidationResult validateCart(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);

        if (items.isEmpty()) {
            return new ValidationResult(false, "Cart is empty");
        }

        // Check stock availability for all items
        for (CartItem item : items) {
            Toy toy = toyDAO.findById(item.getToyId());
            if (toy == null) {
                return new ValidationResult(false, "Product '" + item.getToyName() + "' no longer exists");
            }

            if (toy.getStockQuantity() < item.getQuantity()) {
                return new ValidationResult(false,
                        "Insufficient stock for '" + item.getToyName() + "'. Available: " + toy.getStockQuantity());
            }
        }

        return new ValidationResult(true, "Cart is valid");
    }

    /**
     * ✅ NEW: Validates cart prices match current database prices.
     * Returns list of items with price changes.
     */
    public List<CartItem> validateCartPrices(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        List<CartItem> itemsWithPriceChanges = new java.util.ArrayList<>();

        for (CartItem item : items) {
            Toy toy = toyDAO.findById(item.getToyId());
            if (toy != null && toy.getPrice().compareTo(item.getPrice()) != 0) {
                itemsWithPriceChanges.add(item);
                System.out.println("⚠️  Price change detected for " + item.getToyName() +
                        ": " + item.getPrice() + " → " + toy.getPrice());
            }
        }

        return itemsWithPriceChanges;
    }

    /**
     * ✅ NEW: Refreshes cart item prices to current database prices.
     * Should be called before checkout to ensure accuracy.
     */
    public boolean refreshCartItemPrices(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        boolean allSuccess = true;

        for (CartItem item : items) {
            Toy toy = toyDAO.findById(item.getToyId());
            if (toy != null) {
                if (cartDAO.updateCartItemPrice(item.getCartId(), toy.getPrice())) {
                    System.out.println("✅ Price refreshed for item in cart: " + item.getToyName());
                } else {
                    System.err.println("⚠️  Failed to refresh price for: " + item.getToyName());
                    allSuccess = false;
                }
            }
        }

        return allSuccess;
    }

    /**
     * ✅ NEW: Gets all items with price changes since added to cart.
     */
    public java.util.Map<Integer, java.util.Map<String, java.math.BigDecimal>> getCartPriceChanges(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        java.util.Map<Integer, java.util.Map<String, BigDecimal>> priceChanges = new java.util.HashMap<>();

        for (CartItem item : items) {
            Toy toy = toyDAO.findById(item.getToyId());
            if (toy != null && toy.getPrice().compareTo(item.getPrice()) != 0) {
                java.util.Map<String, BigDecimal> change = new java.util.HashMap<>();
                change.put("oldPrice", item.getPrice());
                change.put("newPrice", toy.getPrice());
                change.put("difference", toy.getPrice().subtract(item.getPrice()));
                priceChanges.put(item.getToyId(), change);
            }
        }

        return priceChanges;
    }


    public int getCartItemCount(int userId) {
        return cartDAO.getCartItemCount(userId);
    }

    public boolean isInCart(int userId, int toyId) {
        return cartDAO.isInCart(userId, toyId);
    }

    /**
     * Inner class for cart summary with UPDATED formatting.
     */
    public static class CartSummary {
        private final BigDecimal subtotal;
        private final BigDecimal tax;
        private final BigDecimal shipping;
        private final BigDecimal total;
        private final int itemCount;

        public CartSummary(BigDecimal subtotal, BigDecimal tax, BigDecimal shipping,
                           BigDecimal total, int itemCount) {
            this.subtotal = subtotal;
            this.tax = tax;
            this.shipping = shipping;
            this.total = total;
            this.itemCount = itemCount;
        }

        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getTax() { return tax; }
        public BigDecimal getShipping() { return shipping; }
        public BigDecimal getTotal() { return total; }
        public int getItemCount() { return itemCount; }

        // ✅ UPDATED FORMATTING with comma separators
        public String getFormattedSubtotal() { return String.format("PKR %,.2f", subtotal); }
        public String getFormattedTax() { return String.format("PKR %,.2f", tax); }
        public String getFormattedShipping() {
            return shipping.compareTo(BigDecimal.ZERO) == 0 ? "FREE" : String.format("PKR %,.2f", shipping);
        }
        public String getFormattedTotal() { return String.format("PKR %,.2f", total); }
    }

    /**
     * Inner class for validation result.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
    }
}