import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class Problem5_AnalyticsDashboard {

    // HashMap<pageUrl, visitCount> for page views
    static HashMap<String, Integer> pageViews = new HashMap<>();
    // HashMap<pageUrl, Set<userId>> for unique visitors
    static HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();
    // HashMap<source, count> for traffic sources
    static HashMap<String, Integer> trafficSources = new HashMap<>();
    static int totalEvents = 0;

    static void processEvent(String url, String userId, String source) {
        totalEvents++;

        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        Set<String> visitors = uniqueVisitors.get(url);
        if (visitors == null) {
            visitors = new HashSet<>();
            uniqueVisitors.put(url, visitors);
        }
        visitors.add(userId);

        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }

    // Sort and return top N pages by visit count
    static List<String> getTopPages(int n) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(pageViews.entrySet());
        for (int i = 0; i < entries.size() - 1; i++) {
            for (int j = 0; j < entries.size() - i - 1; j++) {
                if (entries.get(j).getValue() < entries.get(j + 1).getValue()) {
                    Map.Entry<String, Integer> temp = entries.get(j);
                    entries.set(j, entries.get(j + 1));
                    entries.set(j + 1, temp);
                }
            }
        }

        List<String> topPages = new ArrayList<>();
        for (int i = 0; i < Math.min(n, entries.size()); i++) topPages.add(entries.get(i).getKey());
        return topPages;
    }

    static void getDashboard() {
        System.out.println("\n========== REAL-TIME ANALYTICS DASHBOARD ==========\n");

        System.out.println("Top Pages:");
        List<String> topPages = getTopPages(10);
        int rank = 1;
        for (String page : topPages) {
            int views = pageViews.get(page);
            int unique = uniqueVisitors.get(page).size();
            System.out.println("  " + rank + ". " + page + " - " + views + " views (" + unique + " unique)");
            rank++;
        }

        System.out.println("\nTraffic Sources:");
        int totalTraffic = 0;
        for (int count : trafficSources.values()) totalTraffic += count;

        List<Map.Entry<String, Integer>> sourceEntries = new ArrayList<>(trafficSources.entrySet());
        for (int i = 0; i < sourceEntries.size() - 1; i++) {
            for (int j = 0; j < sourceEntries.size() - i - 1; j++) {
                if (sourceEntries.get(j).getValue() < sourceEntries.get(j + 1).getValue()) {
                    Map.Entry<String, Integer> temp = sourceEntries.get(j);
                    sourceEntries.set(j, sourceEntries.get(j + 1));
                    sourceEntries.set(j + 1, temp);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : sourceEntries) {
            double percentage = (entry.getValue() * 100.0) / totalTraffic;
            System.out.println("  " + entry.getKey() + ": " + String.format("%.0f", percentage) + "% (" + entry.getValue() + " visits)");
        }

        System.out.println("\nTotal Events Processed: " + totalEvents);
        System.out.println("===================================================");
    }

    // Batch updates every 5 seconds concept
    static void simulateBatchUpdate(int batchSize) {
        System.out.println("\n--- Processing batch of " + batchSize + " events ---");
        long startTime = System.currentTimeMillis();

        String[] urls = {"/article/breaking-news", "/sports/championship", "/tech/new-phone",
                "/weather/forecast", "/entertainment/movies", "/politics/election",
                "/business/stocks", "/health/tips"};
        String[] sources = {"Google", "Direct", "Facebook", "Twitter", "Other"};
        int[] sourceWeights = {45, 30, 15, 5, 5};

        for (int i = 0; i < batchSize; i++) {
            String url;
            int urlRandom = (int) (Math.random() * 100);
            if (urlRandom < 40) url = urls[0];
            else if (urlRandom < 70) url = urls[1];
            else url = urls[(int) (Math.random() * urls.length)];

            int sourceRandom = (int) (Math.random() * 100);
            int cumulative = 0;
            int sourceIndex = 0;
            for (int s = 0; s < sourceWeights.length; s++) {
                cumulative += sourceWeights[s];
                if (sourceRandom < cumulative) { sourceIndex = s; break; }
            }

            processEvent(url, "user_" + ((int) (Math.random() * batchSize * 2)), sources[sourceIndex]);
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Batch processed in " + (endTime - startTime) + "ms");
    }

    public static void main(String[] args) {
        System.out.println("=== Real-Time Analytics Dashboard ===\n");

        System.out.println("Processing individual events:");
        processEvent("/article/breaking-news", "user_123", "Google");
        System.out.println("  processEvent({url: \"/article/breaking-news\", userId: \"user_123\", source: \"Google\"})");
        processEvent("/article/breaking-news", "user_456", "Facebook");
        System.out.println("  processEvent({url: \"/article/breaking-news\", userId: \"user_456\", source: \"Facebook\"})");
        processEvent("/sports/championship", "user_789", "Direct");
        System.out.println("  processEvent({url: \"/sports/championship\", userId: \"user_789\", source: \"Direct\"})");
        processEvent("/article/breaking-news", "user_123", "Google");
        System.out.println("  processEvent({url: \"/article/breaking-news\", userId: \"user_123\", source: \"Google\"})");

        simulateBatchUpdate(10000);
        getDashboard();

        System.out.println("\n--- High Throughput Performance Test ---");
        long startTime = System.currentTimeMillis();
        simulateBatchUpdate(100000);
        long endTime = System.currentTimeMillis();
        System.out.println("Total time for 100,000 events: " + (endTime - startTime) + "ms");
        getDashboard();
    }
}
