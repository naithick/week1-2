import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Problem7_AutocompleteSystem {

    // HashMap<query, frequency> for global stats
    static HashMap<String, Integer> queryFrequency = new HashMap<>();

    // Trie + HashMap hybrid for prefix matching
    static class TrieNode {
        HashMap<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord = false;
        String fullQuery = null;
    }

    static TrieNode root = new TrieNode();
    // Cache popular prefix results
    static HashMap<String, List<String>> prefixCache = new HashMap<>();

    static void insertQuery(String query, int frequency) {
        queryFrequency.put(query, frequency);
        TrieNode current = root;
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            TrieNode child = current.children.get(c);
            if (child == null) {
                child = new TrieNode();
                current.children.put(c, child);
            }
            current = child;
        }
        current.isEndOfWord = true;
        current.fullQuery = query;
    }

    static List<String> findWithPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        TrieNode current = root;
        for (int i = 0; i < prefix.length(); i++) {
            TrieNode child = current.children.get(prefix.charAt(i));
            if (child == null) return results;
            current = child;
        }
        collectWords(current, results);
        return results;
    }

    static void collectWords(TrieNode node, List<String> results) {
        if (node.isEndOfWord) results.add(node.fullQuery);
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            collectWords(entry.getValue(), results);
        }
    }

    // Returns top 10 suggestions sorted by frequency
    static List<String> search(String prefix) {
        List<String> cached = prefixCache.get(prefix);
        if (cached != null) return cached;

        List<String> allMatches = findWithPrefix(prefix);
        for (int i = 0; i < allMatches.size() - 1; i++) {
            for (int j = 0; j < allMatches.size() - i - 1; j++) {
                if (queryFrequency.getOrDefault(allMatches.get(j), 0) < queryFrequency.getOrDefault(allMatches.get(j + 1), 0)) {
                    String temp = allMatches.get(j);
                    allMatches.set(j, allMatches.get(j + 1));
                    allMatches.set(j + 1, temp);
                }
            }
        }
        List<String> topResults = new ArrayList<>();
        for (int i = 0; i < Math.min(10, allMatches.size()); i++) topResults.add(allMatches.get(i));
        prefixCache.put(prefix, topResults);
        return topResults;
    }

    static void displaySearch(String prefix) {
        long startTime = System.nanoTime();
        List<String> results = search(prefix);
        long elapsed = System.nanoTime() - startTime;
        System.out.println("search(\"" + prefix + "\") → (" + String.format("%.2f", elapsed / 1000000.0) + "ms)");
        int rank = 1;
        for (String query : results) {
            System.out.println("  " + rank + ". \"" + query + "\" (" + String.format("%,d", queryFrequency.getOrDefault(query, 0)) + " searches)");
            rank++;
        }
        if (results.isEmpty()) System.out.println("  No suggestions found.");
        System.out.println();
    }

    static void updateFrequency(String query) {
        int oldFreq = queryFrequency.getOrDefault(query, 0);
        int newFreq = oldFreq + 1;
        queryFrequency.put(query, newFreq);
        if (oldFreq == 0) insertQuery(query, newFreq);
        for (int i = 1; i <= query.length(); i++) prefixCache.remove(query.substring(0, i));
        System.out.println("updateFrequency(\"" + query + "\") → Frequency: " + oldFreq + " → " + newFreq + (newFreq > 2 ? " (trending)" : ""));
    }

    // Typo correction using edit distance
    static List<String> suggestCorrections(String query) {
        List<String> corrections = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (String storedQuery : queryFrequency.keySet()) {
            if (editDistance(lowerQuery, storedQuery.toLowerCase()) <= 2) corrections.add(storedQuery);
        }
        for (int i = 0; i < corrections.size() - 1; i++) {
            for (int j = 0; j < corrections.size() - i - 1; j++) {
                if (queryFrequency.getOrDefault(corrections.get(j), 0) < queryFrequency.getOrDefault(corrections.get(j + 1), 0)) {
                    String temp = corrections.get(j);
                    corrections.set(j, corrections.get(j + 1));
                    corrections.set(j + 1, temp);
                }
            }
        }
        return corrections;
    }

    static int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
            }
        }
        return dp[a.length()][b.length()];
    }

    public static void main(String[] args) {
        System.out.println("=== Autocomplete System for Search Engine ===\n");

        insertQuery("java tutorial", 1234567);
        insertQuery("javascript", 987654);
        insertQuery("java download", 456789);
        insertQuery("java 21 features", 123456);
        insertQuery("java vs python", 345678);
        insertQuery("javafx tutorial", 89012);
        insertQuery("jackson json", 67890);
        insertQuery("python tutorial", 2345678);
        insertQuery("python download", 1234567);
        insertQuery("python 3.12", 678901);
        insertQuery("programming languages", 890123);
        insertQuery("project management", 456789);
        insertQuery("how to learn coding", 567890);
        insertQuery("html tutorial", 789012);
        insertQuery("http vs https", 345678);
        System.out.println("Loaded " + queryFrequency.size() + " queries.\n");

        displaySearch("jav");
        displaySearch("pyth");
        displaySearch("pro");
        displaySearch("h");

        updateFrequency("java 21 features");
        updateFrequency("java 21 features");
        updateFrequency("java 21 features");
        System.out.println();
        displaySearch("java");

        System.out.println("--- Typo Correction ---");
        String typo = "javscript";
        List<String> corrections = suggestCorrections(typo);
        System.out.println("Did you mean for \"" + typo + "\":");
        for (String c : corrections) System.out.println("  → \"" + c + "\" (" + queryFrequency.get(c) + " searches)");

        System.out.println("\n--- Memory Optimization ---");
        System.out.println("Total queries stored: " + queryFrequency.size());
        System.out.println("Cache size: " + prefixCache.size() + " cached prefixes");
    }
}
