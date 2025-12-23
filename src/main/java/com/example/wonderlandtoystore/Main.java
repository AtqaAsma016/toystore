package com.example.wonderlandtoystore;

import com.example.wonderlandtoystore.utils.Database;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    // 🔁 TOGGLE HERE
    // true  → Guest (no login)
    // false → Customer (login required)
    private static final boolean GUEST_MODE = true;

    @Override
    public void start(Stage primaryStage) {

        // Test database connection
        Database db = Database.getInstance();
        if (db.testConnection()) {
            System.out.println("✅ Connection Successful: Connected to MySQL!");
            System.out.println("📊 " + db.getPoolStats());
        } else {
            System.err.println("❌ Database connection failed!");
            showDatabaseError(primaryStage);
            return;
        }

        // Set up SceneManager
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.setPrimaryStage(primaryStage);

        // 🔁 GUEST vs CUSTOMER decision
        if (GUEST_MODE) {
            sceneManager.switchScene(
                    "dashboard.fxml",
                    "Wonderland Toy Store - Guest",
                    null
            );
            System.out.println("👤 Guest mode enabled");
        } else {
            sceneManager.switchScene(
                    "login.fxml",
                    "Login - Wonderland Toy Store",
                    null
            );
            System.out.println("🔐 Login required");
        }

        // Configure stage with responsive sizing
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setMaximized(true);
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);

        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Application closing...");
            db.closePool();
        });
    }

    @Override
    public void stop() {
        Database.getInstance().closePool();
        System.out.println("✅ Application closed successfully.");
    }

    private void showDatabaseError(Stage stage) {
        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);

        alert.setTitle("Database Connection Error");
        alert.setHeaderText("Cannot Connect to Database");
        alert.setContentText(
                "Failed to connect to MySQL database.\n\n" +
                        "Please ensure:\n" +
                        "1. XAMPP MySQL is running\n" +
                        "2. Database 'wonderland_toystore' exists\n" +
                        "3. Connection settings in Database.java are correct\n\n" +
                        "Application will now close."
        );
        alert.showAndWait();
        System.exit(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
