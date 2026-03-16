import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Problem3_DNSCache {

    // Entry class: domain, ipAddress, timestamp, expiryTime
    static class DNSEntry {
        String domain;
        String ipAddress;
        long timestamp;
        long expiryTime;

        DNSEntry(String domain, String ipAddress, long timestamp, long expiryTime) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.timestamp = timestamp;
            this.expiryTime = expiryTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    static int MAX_CACHE_SIZE = 5;

    // LinkedHashMap with access-order for LRU eviction
    static LinkedHashMap<String, DNSEntry> cache = new LinkedHashMap<String, DNSEntry>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
            if (size() > MAX_CACHE_SIZE) {
                System.out.println("  [LRU Eviction] Removed: " + eldest.getKey());
                return true;
            }
            return false;
        }
    };

    // Track hits/misses for statistics
    static int cacheHits = 0;
    static int cacheMisses = 0;
    static int cacheExpired = 0;
    static long totalLookupTime = 0;
    static int totalLookups = 0;
    static int DEFAULT_TTL = 300;

    // Simulate upstream DNS query
    static String queryUpstreamDNS(String domain) {
        try { Thread.sleep(10); } catch (InterruptedException e) { }

        HashMap<String, String> upstreamDNS = new HashMap<>();
        upstreamDNS.put("google.com", "172.217.14.206");
        upstreamDNS.put("facebook.com", "157.240.1.35");
        upstreamDNS.put("twitter.com", "104.244.42.65");
        upstreamDNS.put("amazon.com", "176.32.103.205");
        upstreamDNS.put("github.com", "140.82.121.4");
        upstreamDNS.put("netflix.com", "54.237.226.164");
        upstreamDNS.put("reddit.com", "151.101.1.140");
        return upstreamDNS.getOrDefault(domain, "0.0.0.0");
    }

    // Background cleanup of expired entries
    static void cleanExpiredEntries() {
        java.util.List<String> expiredKeys = new java.util.ArrayList<>();
        for (Map.Entry<String, DNSEntry> entry : cache.entrySet()) {
            if (entry.getValue().isExpired()) expiredKeys.add(entry.getKey());
        }
        for (String key : expiredKeys) {
            cache.remove(key);
            System.out.println("  [Cleanup] Expired entry removed: " + key);
        }
    }

    static String resolve(String domain) {
        long startTime = System.nanoTime();
        totalLookups++;

        DNSEntry entry = cache.get(domain);

        if (entry != null) {
            if (entry.isExpired()) {
                cache.remove(domain);
                cacheExpired++;
                String ipAddress = queryUpstreamDNS(domain);
                long now = System.currentTimeMillis();
                cache.put(domain, new DNSEntry(domain, ipAddress, now, now + (DEFAULT_TTL * 1000)));
                long elapsed = (System.nanoTime() - startTime) / 1000000;
                totalLookupTime += elapsed;
                System.out.println("resolve(\"" + domain + "\") → Cache EXPIRED → Query upstream → "
                        + ipAddress + " (TTL: " + DEFAULT_TTL + "s)");
                return ipAddress;
            } else {
                cacheHits++;
                long elapsed = (System.nanoTime() - startTime) / 1000000;
                totalLookupTime += elapsed;
                double elapsedMs = (System.nanoTime() - startTime) / 1000000.0;
                System.out.println("resolve(\"" + domain + "\") → Cache HIT → "
                        + entry.ipAddress + " (retrieved in " + String.format("%.1f", elapsedMs) + "ms)");
                return entry.ipAddress;
            }
        } else {
            cacheMisses++;
            String ipAddress = queryUpstreamDNS(domain);
            long now = System.currentTimeMillis();
            cache.put(domain, new DNSEntry(domain, ipAddress, now, now + (DEFAULT_TTL * 1000)));
            long elapsed = (System.nanoTime() - startTime) / 1000000;
            totalLookupTime += elapsed;
            System.out.println("resolve(\"" + domain + "\") → Cache MISS → Query upstream → "
                    + ipAddress + " (TTL: " + DEFAULT_TTL + "s)");
            return ipAddress;
        }
    }

    static void getCacheStats() {
        int total = cacheHits + cacheMisses + cacheExpired;
        double hitRate = total > 0 ? (cacheHits * 100.0) / total : 0;
        double avgLookupTime = totalLookups > 0 ? (double) totalLookupTime / totalLookups : 0;

        System.out.println("\ngetCacheStats() →");
        System.out.println("  Hit Rate: " + String.format("%.1f", hitRate) + "%");
        System.out.println("  Cache Hits: " + cacheHits);
        System.out.println("  Cache Misses: " + cacheMisses);
        System.out.println("  Cache Expired: " + cacheExpired);
        System.out.println("  Avg Lookup Time: " + String.format("%.1f", avgLookupTime) + "ms");
        System.out.println("  Current Cache Size: " + cache.size() + "/" + MAX_CACHE_SIZE);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== DNS Cache with TTL ===\n");

        resolve("google.com");
        System.out.println();
        resolve("google.com");
        System.out.println();

        resolve("facebook.com");
        resolve("twitter.com");
        resolve("amazon.com");
        resolve("github.com");
        System.out.println();

        resolve("facebook.com");
        resolve("twitter.com");
        System.out.println();

        resolve("netflix.com");
        resolve("reddit.com");
        System.out.println();

        System.out.println("--- Testing TTL Expiration ---");
        DEFAULT_TTL = 1;
        resolve("google.com");
        System.out.println("Waiting for TTL to expire...");
        Thread.sleep(1500);
        resolve("google.com");
        System.out.println();

        System.out.println("--- Running Cleanup ---");
        cleanExpiredEntries();
        getCacheStats();
    }
}
