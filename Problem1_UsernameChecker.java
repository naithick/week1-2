import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Problem1_UsernameChecker {

    // HashMap for instant lookup: username -> userId mapping
    static HashMap<String, Integer> usernameMap = new HashMap<>();
    // Separate HashMap for attempt frequency counting
    static HashMap<String, Integer> attemptFrequency = new HashMap<>();
    static int nextUserId = 1;

    public static boolean registerUser(String username) {
        if (usernameMap.containsKey(username)) {
            System.out.println("Username '" + username + "' is already taken.");
            return false;
        }
        usernameMap.put(username, nextUserId);
        System.out.println("Username '" + username + "' registered with userId: " + nextUserId);
        nextUserId++;
        return true;
    }

    // O(1) lookup to check if username exists
    public static boolean checkAvailability(String username) {
        int count = attemptFrequency.getOrDefault(username, 0);
        attemptFrequency.put(username, count + 1);

        boolean available = !usernameMap.containsKey(username);
        System.out.println("checkAvailability(\"" + username + "\") → " + available
                + (available ? " (available)" : " (already taken)"));
        return available;
    }

    // Suggest alternatives by appending numbers or modifying characters
    public static List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!usernameMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        String dotVersion = username.replace("_", ".");
        if (!dotVersion.equals(username) && !usernameMap.containsKey(dotVersion)) {
            suggestions.add(dotVersion);
        }

        String dashVersion = username.replace("_", "-");
        if (!dashVersion.equals(username) && !usernameMap.containsKey(dashVersion)) {
            suggestions.add(dashVersion);
        }

        String prefixed = "_" + username;
        if (!usernameMap.containsKey(prefixed)) {
            suggestions.add(prefixed);
        }

        System.out.print("suggestAlternatives(\"" + username + "\") → [");
        for (int i = 0; i < suggestions.size(); i++) {
            System.out.print("\"" + suggestions.get(i) + "\"");
            if (i < suggestions.size() - 1) System.out.print(", ");
        }
        System.out.println("]");

        return suggestions;
    }

    public static String getMostAttempted() {
        String mostAttempted = null;
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        if (mostAttempted != null) {
            System.out.println("getMostAttempted() → \"" + mostAttempted
                    + "\" (" + maxAttempts + " attempts)");
        } else {
            System.out.println("getMostAttempted() → No attempts recorded");
        }
        return mostAttempted;
    }

    public static void printAttemptStats() {
        System.out.println("\n--- Attempt Statistics ---");
        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            System.out.println("  " + entry.getKey() + " → " + entry.getValue() + " attempts");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Social Media Username Availability Checker ===\n");

        registerUser("john_doe");
        registerUser("admin");
        registerUser("test_user");
        registerUser("cool_guy");
        registerUser("jane_doe");
        System.out.println();

        checkAvailability("john_doe");
        checkAvailability("jane_smith");
        checkAvailability("admin");
        System.out.println();

        for (int i = 0; i < 10543; i++) {
            int count = attemptFrequency.getOrDefault("admin", 0);
            attemptFrequency.put("admin", count + 1);
        }

        suggestAlternatives("john_doe");
        System.out.println();

        getMostAttempted();
        printAttemptStats();

        System.out.println("\n--- Simulating 1000 username checks ---");
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            usernameMap.containsKey("user_" + i);
        }
        long endTime = System.currentTimeMillis();
        System.out.println("1000 checks completed in " + (endTime - startTime) + "ms");
        System.out.println("Average time per check: O(1) - constant time");
    }
}
