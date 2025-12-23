package com.example.wonderlandtoystore.utils;

import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.User;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class for exporting data to CSV files.
 */
public class CSVExporter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Exports customers to CSV file.
     *
     * @param customers List of customers to export
     * @param stage Parent stage for file chooser
     * @return true if export successful, false otherwise
     */
    public static boolean exportCustomers(List<User> customers, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Customers to CSV");
        fileChooser.setInitialFileName("customers_export.csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false; // User cancelled
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write header
            writer.append("Customer ID,Full Name,Username,Email,Role,Registration Date\n");

            // Write data
            for (User customer : customers) {
                writer.append(String.valueOf(customer.getUserId())).append(",");
                writer.append(escapeCsv(customer.getFullName())).append(",");
                writer.append(escapeCsv(customer.getUsername())).append(",");
                writer.append(escapeCsv(customer.getEmail())).append(",");
                writer.append(customer.getRole().toString()).append(",");
                writer.append(customer.getCreatedAt().format(DATE_FORMATTER));
                writer.append("\n");
            }

            System.out.println("✅ Customers exported successfully to: " + file.getAbsolutePath());
            return true;

        } catch (IOException e) {
            System.err.println("❌ Error exporting customers: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Exports orders to CSV file.
     *
     * @param orders List of orders to export
     * @param stage Parent stage for file chooser
     * @return true if export successful, false otherwise
     */
    public static boolean exportOrders(List<Order> orders, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Orders to CSV");
        fileChooser.setInitialFileName("orders_export.csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false; // User cancelled
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write header
            writer.append("Order ID,User ID,Order Date,Subtotal,Tax,Shipping,Total,Status,Total Items\n");

            // Write data
            for (Order order : orders) {
                writer.append(String.valueOf(order.getOrderId())).append(",");
                writer.append(String.valueOf(order.getUserId())).append(",");
                writer.append(order.getOrderDate().format(DATE_FORMATTER)).append(",");
                writer.append(String.valueOf(order.getSubtotal())).append(",");
                writer.append(String.valueOf(order.getTax())).append(",");
                writer.append(String.valueOf(order.getShipping())).append(",");
                writer.append(String.valueOf(order.getTotal())).append(",");
                writer.append(order.getStatus().toString()).append(",");
                writer.append(String.valueOf(order.getTotalItems()));
                writer.append("\n");
            }

            System.out.println("✅ Orders exported successfully to: " + file.getAbsolutePath());
            return true;

        } catch (IOException e) {
            System.err.println("❌ Error exporting orders: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Exports customers with order statistics to CSV file.
     *
     * @param customers List of customers to export
     * @param orderCounts Array of order counts per customer (same order as customers list)
     * @param totalSpent Array of total spent per customer (same order as customers list)
     * @param stage Parent stage for file chooser
     * @return true if export successful, false otherwise
     */
    public static boolean exportCustomersWithStats(List<User> customers, int[] orderCounts,
                                                   double[] totalSpent, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Customer Statistics to CSV");
        fileChooser.setInitialFileName("customer_statistics.csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false; // User cancelled
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write header
            writer.append("Customer ID,Full Name,Username,Email,Total Orders,Total Spent ($),Average Order ($),Registration Date\n");

            // Write data
            for (int i = 0; i < customers.size(); i++) {
                User customer = customers.get(i);
                int orders = orderCounts[i];
                double spent = totalSpent[i];
                double avgOrder = orders > 0 ? spent / orders : 0;

                writer.append(String.valueOf(customer.getUserId())).append(",");
                writer.append(escapeCsv(customer.getFullName())).append(",");
                writer.append(escapeCsv(customer.getUsername())).append(",");
                writer.append(escapeCsv(customer.getEmail())).append(",");
                writer.append(String.valueOf(orders)).append(",");
                writer.append(String.format("%.2f", spent)).append(",");
                writer.append(String.format("%.2f", avgOrder)).append(",");
                writer.append(customer.getCreatedAt().format(DATE_FORMATTER));
                writer.append("\n");
            }

            System.out.println("✅ Customer statistics exported successfully to: " + file.getAbsolutePath());
            return true;

        } catch (IOException e) {
            System.err.println("❌ Error exporting customer statistics: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Escapes special characters for CSV format.
     *
     * @param value String value to escape
     * @return Escaped string safe for CSV
     */
    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        // If value contains comma, quote, or newline, wrap in quotes and escape quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}