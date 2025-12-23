//package com.example.wonderlandtoystore.utils;
//
//import com.example.wonderlandtoystore.models.User;
//import javafx.fxml.FXMLLoader;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.stage.Stage;
//
//import java.io.IOException;
//
///**
// * Utility class for managing scene transitions and user sessions.
// */
//public class SceneManager {
//    private static SceneManager instance;
//    private Stage primaryStage;
//    private User currentUser;
//
//    private SceneManager() {
//    }
//
//    /**
//     * Gets the singleton instance.
//     */
//    public static synchronized SceneManager getInstance() {
//        if (instance == null) {
//            instance = new SceneManager();
//        }
//        return instance;
//    }
//
//    /**
//     * Sets the primary stage.
//     */
//    public void setPrimaryStage(Stage stage) {
//        this.primaryStage = stage;
//    }
//
//    /**
//     * Gets the primary stage.
//     */
//    public Stage getPrimaryStage() {
//        return primaryStage;
//    }
//
//    /**
//     * Gets the current logged-in user.
//     */
//    public User getCurrentUser() {
//        return currentUser;
//    }
//
//    /**
//     * Sets the current logged-in user.
//     */
//    public void setCurrentUser(User user) {
//        this.currentUser = user;
//    }
//
//    /**
//     * Switches to a new scene.
//     *
//     * @param fxmlFile the FXML file name (must be in resources/views/)
//     * @param title    the window title
//     * @param user     the user to set as current (can be null)
//     */
//    public void switchScene(String fxmlFile, String title, User user) {
//        try {
//            // Set current user
//            this.currentUser = user;
//
//            // Load FXML
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/" + fxmlFile));
//            Parent root = loader.load();
//
//            // Create and set scene
//            Scene scene = new Scene(root, 1200, 800);
//            primaryStage.setScene(scene);
//            primaryStage.setTitle(title);
//            primaryStage.show();
//
//        } catch (IOException e) {
//            System.err.println("Error loading scene: " + fxmlFile);
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * Logs out the current user and returns to login screen.
//     */
//    public void logout() {
//        this.currentUser = null;
//        switchScene("login.fxml", "Login - Wonderland Toy Store", null);
//    }
//}

package com.example.wonderlandtoystore.utils;

import com.example.wonderlandtoystore.models.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for managing scene transitions and user sessions.
 */
public class SceneManager {
    private static SceneManager instance;
    private Stage primaryStage;
    private User currentUser;
    private final Map<String, Object> sharedData;

    private SceneManager() {
        this.sharedData = new HashMap<>();
    }

    /**
     * Gets the singleton instance.
     */
    public static synchronized SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    /**
     * Sets the primary stage.
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Gets the primary stage.
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Gets the current logged-in user.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Sets the current logged-in user.
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Stores shared data that can be accessed across scenes.
     */
    public void putData(String key, Object value) {
        sharedData.put(key, value);
    }

    /**
     * Retrieves shared data.
     */
    public Object getData(String key) {
        return sharedData.get(key);
    }

    /**
     * Clears shared data.
     */
    public void clearData() {
        sharedData.clear();
    }

    /**
     * Switches to a new scene.
     *
     * @param fxmlFile the FXML file name (must be in resources/views/)
     * @param title    the window title
     * @param user     the user to set as current (can be null)
     */
    public void switchScene(String fxmlFile, String title, User user) {
        try {
            // Set current user
            this.currentUser = user;

            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/" + fxmlFile));
            Parent root = loader.load();

            // Create scene without fixed dimensions - let content size determine scene size
            Scene scene = new Scene(root);

            // Apply global styles if available
            try {
                scene.getStylesheets().add(getClass().getResource("/css/global.css").toExternalForm());
            } catch (Exception e) {
                // Global CSS not found, ignore
            }

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);

            // Ensure window is properly sized and displayed
            if (!primaryStage.isShowing()) {
                primaryStage.show();
            } else {
                // Scene changed, sizeToScene adjusts to new content
                primaryStage.sizeToScene();
            }

            System.out.println("✅ Switched to: " + fxmlFile + " | User: " +
                    (user != null ? user.getUsername() : "Guest"));

        } catch (IOException e) {
            System.err.println("❌ Error loading scene: " + fxmlFile);
            e.printStackTrace();
            showErrorDialog("Navigation Error",
                    "Could not load page: " + fxmlFile,
                    "Please contact support if this persists.");
        }
    }

    /**
     * Logs out the current user and returns to login screen.
     */
    public void logout() {
        System.out.println("👋 User logged out: " +
                (currentUser != null ? currentUser.getUsername() : "Unknown"));
        this.currentUser = null;
        clearData();
        switchScene("login.fxml", "Login - Wonderland Toy Store", null);
    }

    /**
     * Shows an error dialog.
     */
    private void showErrorDialog(String title, String header, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}