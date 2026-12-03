package com.demo.inventory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
  InventoryService — a small inventory service for the SonarQube demo.
 
  This class deliberately contains a handful of common code smells and bugs
  so the first SonarQube scan has something interesting to report.
 */
public class InventoryService {

    private List<String> items = new ArrayList<String>();
    private static int totalAdded = 0;

    // Bug: sonar will flag comparing strings with == instead of .equals()
    public boolean findItem(String name) {
        for (String item : items) {
            if (item == name) {
                return true;
            }
        }
        return false;
    }

    // Bug: integer division that silently truncates
    public int averageOrderSize(int totalUnits, int orderCount) {
        return totalUnits / orderCount;
    }

    // Code smell: unused parameter, empty catch block hides failures
    public void addItem(String item, int quantity, String sku) {
        try {
            items.add(item + ":" + sku);
            totalAdded++;
        } catch (Exception e) {
        }
    }

    // Code smell: duplicated logic, magic number
    public double calculateBulkDiscount(double price, int quantity) {
        if (quantity >= 100) {
            return price * quantity * 0.85;
        } else if (quantity >= 10) {
            return price * quantity * 0.9;
        }
        return price * quantity * 1.0;
    }

    // Security hotspot: hard-coded credential sonar will want you to review
    public Connection getDatabaseConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:postgresql://localhost:5432/inventory?user=svc&password=admin123");
    }

    // Code smell: method does two things, poor cohesion
    public void processOrder(String orderId, boolean rush) {
        if (orderId == null) {
            System.out.println("Order is null!");
            return;
        }
        System.out.println("Processing order " + orderId);
        if (rush) {
            System.out.println("Rush order, moving to front of queue");
            totalAdded = totalAdded + 1;
        }
    }

    public int getItemCount() {
        return items.size();
    }
}