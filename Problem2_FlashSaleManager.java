import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Problem2_FlashSaleManager {

    // HashMap<productId, stockCount> for instant stock lookup
    static HashMap<String, Integer> stockMap = new HashMap<>();
    // LinkedHashMap for waiting list (FIFO order)
    static LinkedHashMap<String, List<Integer>> waitingList = new LinkedHashMap<>();
    static HashMap<String, List<Integer>> purchaseHistory = new HashMap<>();

    public static int checkStock(String productId) {
        int stock = stockMap.getOrDefault(productId, 0);
        System.out.println("checkStock(\"" + productId + "\") → " + stock + " units available");
        return stock;
    }

    public static void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new ArrayList<>());
        purchaseHistory.put(productId, new ArrayList<>());
        System.out.println("Product '" + productId + "' added with " + stock + " units.");
    }

    // Synchronized for thread safety during concurrent purchases
    public static synchronized boolean purchaseItem(String productId, int userId) {
        int currentStock = stockMap.getOrDefault(productId, 0);

        if (currentStock > 0) {
            // Atomic decrement
            stockMap.put(productId, currentStock - 1);
            purchaseHistory.get(productId).add(userId);
            System.out.println("purchaseItem(\"" + productId + "\", userId=" + userId
                    + ") → Success, " + (currentStock - 1) + " units remaining");
            return true;
        } else {
            List<Integer> waitList = waitingList.get(productId);
            if (waitList == null) {
                waitList = new ArrayList<>();
                waitingList.put(productId, waitList);
            }
            waitList.add(userId);
            int position = waitList.size();
            System.out.println("purchaseItem(\"" + productId + "\", userId=" + userId
                    + ") → Added to waiting list, position #" + position);
            return false;
        }
    }

    public static void restockProduct(String productId, int additionalStock) {
        int currentStock = stockMap.getOrDefault(productId, 0);
        stockMap.put(productId, currentStock + additionalStock);
        System.out.println("\nRestocked '" + productId + "' with " + additionalStock + " units.");

        List<Integer> waitList = waitingList.get(productId);
        if (waitList != null && !waitList.isEmpty()) {
            System.out.println("Processing waiting list...");
            List<Integer> processed = new ArrayList<>();
            for (int userId : waitList) {
                int stock = stockMap.getOrDefault(productId, 0);
                if (stock > 0) {
                    stockMap.put(productId, stock - 1);
                    processed.add(userId);
                    System.out.println("  → userId=" + userId + " fulfilled from waiting list");
                } else {
                    break;
                }
            }
            waitList.removeAll(processed);
        }
    }

    public static int getWaitingPosition(String productId, int userId) {
        List<Integer> waitList = waitingList.get(productId);
        if (waitList != null) {
            int position = waitList.indexOf(userId);
            if (position >= 0) return position + 1;
        }
        return -1;
    }

    public static void printStatistics() {
        System.out.println("\n--- Flash Sale Statistics ---");
        for (Map.Entry<String, Integer> entry : stockMap.entrySet()) {
            String productId = entry.getKey();
            int remaining = entry.getValue();
            int sold = purchaseHistory.get(productId).size();
            int waiting = waitingList.get(productId).size();
            System.out.println("Product: " + productId);
            System.out.println("  Stock remaining: " + remaining);
            System.out.println("  Units sold: " + sold);
            System.out.println("  Waiting list size: " + waiting);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== E-commerce Flash Sale Inventory Manager ===\n");

        addProduct("IPHONE15_256GB", 100);
        addProduct("PS5_DISC", 50);
        System.out.println();

        checkStock("IPHONE15_256GB");
        System.out.println();

        purchaseItem("IPHONE15_256GB", 12345);
        purchaseItem("IPHONE15_256GB", 67890);
        purchaseItem("IPHONE15_256GB", 11111);
        System.out.println();

        System.out.println("--- Selling remaining stock ---");
        for (int i = 0; i < 97; i++) {
            int userId = 20000 + i;
            int currentStock = stockMap.getOrDefault("IPHONE15_256GB", 0);
            if (currentStock > 0) {
                stockMap.put("IPHONE15_256GB", currentStock - 1);
                purchaseHistory.get("IPHONE15_256GB").add(userId);
            }
        }
        System.out.println("97 more units sold.");
        checkStock("IPHONE15_256GB");
        System.out.println();

        purchaseItem("IPHONE15_256GB", 99999);
        purchaseItem("IPHONE15_256GB", 88888);
        purchaseItem("IPHONE15_256GB", 77777);
        System.out.println();

        restockProduct("IPHONE15_256GB", 5);
        printStatistics();

        System.out.println("\n--- Performance Benchmark ---");
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 50000; i++) {
            stockMap.containsKey("IPHONE15_256GB");
            stockMap.getOrDefault("IPHONE15_256GB", 0);
        }
        long endTime = System.currentTimeMillis();
        System.out.println("50,000 stock checks completed in " + (endTime - startTime) + "ms");
    }
}
