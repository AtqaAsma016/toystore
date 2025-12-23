package com.example.wonderlandtoystore.services;

import com.example.wonderlandtoystore.dao.CategoryDAO;
import com.example.wonderlandtoystore.dao.ToyDAO;
import com.example.wonderlandtoystore.models.Category;
import com.example.wonderlandtoystore.models.Toy;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for toy management operations.
 */
public class ToyService {
    private final ToyDAO toyDAO;
    private final CategoryDAO categoryDAO;
    private static final int LOW_STOCK_THRESHOLD = 10;

    public ToyService() {
        this.toyDAO = new ToyDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Creates a new toy.
     *
     * @param toy the Toy object
     * @return toy ID if successful, -1 otherwise
     */
    public int createToy(Toy toy) {
        // Validate toy data
        if (!validateToyData(toy)) {
            return -1;
        }

        return toyDAO.createToy(toy);
    }

    /**
     * Updates an existing toy.
     *
     * @param toy the Toy object with updated data
     * @return true if successful, false otherwise
     */
    public boolean updateToy(Toy toy) {
        // Validate toy data
        if (!validateToyData(toy)) {
            return false;
        }

        return toyDAO.updateToy(toy);
    }

    /**
     * Deletes a toy.
     *
     * @param toyId the toy ID
     * @return true if successful, false otherwise
     */
    public boolean deleteToy(int toyId) {
        return toyDAO.deleteToy(toyId);
    }

    /**
     * Gets all toys.
     *
     * @return List of all toys
     */
    public List<Toy> getAllToys() {
        return toyDAO.getAllToys();
    }

    /**
     * Gets toys by category.
     *
     * @param categoryId the category ID
     * @return List of toys in the category
     */
    public List<Toy> getToysByCategory(int categoryId) {
        return toyDAO.getToysByCategory(categoryId);
    }

    /**
     * Searches toys by name.
     *
     * @param searchTerm the search term
     * @return List of matching toys
     */
    public List<Toy> searchToys(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllToys();
        }
        return toyDAO.searchToysByName(searchTerm.trim());
    }

    /**
     * Gets a toy by ID.
     *
     * @param toyId the toy ID
     * @return Toy object if found, null otherwise
     */
    public Toy getToyById(int toyId) {
        return toyDAO.findById(toyId);
    }

    /**
     * Gets low stock toys.
     *
     * @return List of toys with low stock
     */
    public List<Toy> getLowStockToys() {
        return toyDAO.getLowStockToys(LOW_STOCK_THRESHOLD);
    }

    /**
     * Gets out of stock toys.
     *
     * @return List of toys with zero stock
     */
    public List<Toy> getOutOfStockToys() {
        return toyDAO.getOutOfStockToys();
    }

    /**
     * Updates toy stock.
     *
     * @param toyId    the toy ID
     * @param quantity the new stock quantity
     * @return true if successful, false otherwise
     */
    public boolean updateStock(int toyId, int quantity) {
        if (quantity < 0) {
            System.err.println("Stock update failed: Quantity cannot be negative");
            return false;
        }
        return toyDAO.updateStock(toyId, quantity);
    }

    /**
     * ✅ NEW: Updates the price of a toy with validation and audit trail.
     *
     * @param toyId        the toy ID
     * @param newPrice     the new price
     * @param adminUserId  the admin user making the change
     * @return true if successful, false otherwise
     */
    public boolean updateProductPrice(int toyId, BigDecimal newPrice, int adminUserId) {
        // Validate price
        if (!validatePrice(newPrice)) {
            return false;
        }

        // Verify toy exists
        Toy toy = getToyById(toyId);
        if (toy == null) {
            System.err.println("Price update failed: Toy not found (id=" + toyId + ")");
            return false;
        }

        return toyDAO.updatePrice(toyId, newPrice, adminUserId);
    }

    /**
     * ✅ NEW: Gets price history for a toy (audit trail).
     *
     * @param toyId the toy ID
     * @return List of price history entries
     */
    public List<java.util.Map<String, Object>> getPriceHistory(int toyId) {
        return toyDAO.getPriceHistory(toyId);
    }

    /**
     * ✅ NEW: Validates a price change.
     *
     * @param oldPrice the old price
     * @param newPrice the new price
     * @return true if valid change, false otherwise
     */
    public boolean validatePriceChange(BigDecimal oldPrice, BigDecimal newPrice) {
        if (!validatePrice(newPrice)) {
            return false;
        }

        if (oldPrice != null && newPrice.compareTo(oldPrice) == 0) {
            System.err.println("Price validation warning: New price is same as old price");
            return true; // Not really an error, just a warning
        }

        return true;
    }

    /**
     * ✅ NEW: Validates individual price value.
     *
     * @param price the price to validate
     * @return true if valid, false otherwise
     */
    private boolean validatePrice(BigDecimal price) {
        if (price == null) {
            System.err.println("Price validation failed: Price cannot be null");
            return false;
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            System.err.println("Price validation failed: Price must be greater than 0");
            return false;
        }

        // Max price: 999,999.99
        if (price.compareTo(new BigDecimal("999999.99")) > 0) {
            System.err.println("Price validation failed: Price cannot exceed 999,999.99");
            return false;
        }

        // Check scale (must be 2 decimal places)
        if (price.scale() > 2) {
            System.err.println("Price validation failed: Price cannot have more than 2 decimal places");
            return false;
        }

        return true;
    }

    /**
     * ✅ NEW: Gets current price of a toy.
     *
     * @param toyId the toy ID
     * @return current price or null if toy not found
     */
    public BigDecimal getCurrentPrice(int toyId) {
        Toy toy = getToyById(toyId);
        return toy != null ? toy.getPrice() : null;
    }


    /**
     * Gets all categories.
     *
     * @return List of all categories
     */
    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    /**
     * Validates toy data.
     */
    private boolean validateToyData(Toy toy) {
        if (toy.getToyName() == null || toy.getToyName().trim().isEmpty()) {
            System.err.println("Validation failed: Toy name is required");
            return false;
        }

        if (toy.getPrice() == null || toy.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            System.err.println("Validation failed: Price must be non-negative");
            return false;
        }

        if (toy.getStockQuantity() < 0) {
            System.err.println("Validation failed: Stock quantity cannot be negative");
            return false;
        }

        if (toy.getCategoryId() <= 0) {
            System.err.println("Validation failed: Valid category is required");
            return false;
        }

        // Verify category exists
        Category category = categoryDAO.findById(toy.getCategoryId());
        if (category == null) {
            System.err.println("Validation failed: Category does not exist");
            return false;
        }

        return true;
    }
}