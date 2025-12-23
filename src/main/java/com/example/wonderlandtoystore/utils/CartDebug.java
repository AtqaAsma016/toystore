package com.example.wonderlandtoystore.utils;

import com.example.wonderlandtoystore.services.CartService;

/**
 * Small helper to test adding to cart and DB connectivity.
 * Run from IDE or with: mvn -q exec:java -Dexec.mainClass="com.example.wonderlandtoystore.utils.CartDebug"
 */
public class CartDebug {
    public static void main(String[] args) {
        Database db = Database.getInstance();
        System.out.println("Testing DB connection...");
        boolean ok = db.testConnection();
        System.out.println("DB connection: " + ok);

        if (!ok) {
            System.err.println("Database is not reachable. Check DB_URL, user and password in Database.java");
            return;
        }

        CartService cartService = new CartService();

        int sampleUserId = 2; // change to an existing user id in your DB
        int sampleToyId = 1;  // change to an existing toy id in your DB

        System.out.println("Attempting to add toy id=" + sampleToyId + " for user id=" + sampleUserId);
        boolean added = cartService.addToCart(sampleUserId, sampleToyId, 1);
        System.out.println("Add to cart result: " + added);
    }
}

