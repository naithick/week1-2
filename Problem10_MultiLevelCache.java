import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;

public class Problem10_MultiLevelCache {

    static class VideoData {
        String videoId;
        String title;
        int sizeMB;
        int accessCount;

        VideoData(String videoId, String title, int sizeMB) {
            this.videoId = videoId;
            this.title = title;
            this.sizeMB = sizeMB;
            this.accessCount = 0;
        }
    }

    // L1: LinkedHashMap<videoId, VideoData> (access-order for LRU)
    static int L1_MAX_SIZE = 5;
    static LinkedHashMap<String, VideoData> l1Cache = new LinkedHashMap<String, VideoData>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
            if (size() > L1_MAX_SIZE) {
                System.out.println("    [L1 Eviction] Removed: " + eldest.getKey());
                l2Cache.put(eldest.getKey(), eldest.getValue());
                return true;
            }
            return false;
        }
    };

    // L2: HashMap<videoId, VideoData> (SSD-backed)
    static int L2_MAX_SIZE = 15;
    static LinkedHashMap<String, VideoData> l2Cache = new LinkedHashMap<String, VideoData>(16, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
            if (size() > L2_MAX_SIZE) {
                System.out.println("    [L2 Eviction] Removed: " + eldest.getKey());
                return true;
            }
            return false;
        }
    };

    // L3: Database (slow, all videos)
    static HashMap<String, VideoData> database = new HashMap<>();
    // Track access count for promotion decisions
    static HashMap<String, Integer> accessCounts = new HashMap<>();
    // Promote from L2→L1 if access count > threshold
    static int PROMOTION_THRESHOLD = 3;

    static int l1Hits = 0;
    static int l2Hits = 0;
    static int l3Hits = 0;
    static long totalL1Time = 0;
    static long totalL2Time = 0;
    static long totalL3Time = 0;

    static VideoData queryDatabase(String videoId) {
        try { Thread.sleep(10); } catch (InterruptedException e) { }
        return database.get(videoId);
    }

    static VideoData getVideo(String videoId) {
        System.out.println("getVideo(\"" + videoId + "\")");
        long startTime = System.nanoTime();
        int count = accessCounts.getOrDefault(videoId, 0) + 1;
        accessCounts.put(videoId, count);

        VideoData video = l1Cache.get(videoId);
        if (video != null) {
            l1Hits++;
            long elapsed = System.nanoTime() - startTime;
            totalL1Time += elapsed;
            System.out.println("  → L1 Cache HIT (" + String.format("%.1f", elapsed / 1000000.0) + "ms)");
            return video;
        }
        System.out.println("  → L1 Cache MISS");

        video = l2Cache.get(videoId);
        if (video != null) {
            l2Hits++;
            totalL2Time += System.nanoTime() - startTime;
            System.out.println("  → L2 Cache HIT (" + String.format("%.1f", (System.nanoTime() - startTime) / 1000000.0) + "ms)");
            if (count >= PROMOTION_THRESHOLD) {
                l2Cache.remove(videoId);
                l1Cache.put(videoId, video);
                System.out.println("  → Promoted to L1 (access count: " + count + ")");
            }
            System.out.println("  → Total: " + String.format("%.1f", (System.nanoTime() - startTime) / 1000000.0) + "ms");
            return video;
        }
        System.out.println("  → L2 Cache MISS");

        video = queryDatabase(videoId);
        if (video != null) {
            l3Hits++;
            totalL3Time += System.nanoTime() - startTime;
            System.out.println("  → L3 Database HIT (" + String.format("%.1f", (System.nanoTime() - startTime) / 1000000.0) + "ms)");
            l2Cache.put(videoId, video);
            System.out.println("  → Added to L2 (access count: " + count + ")");
            System.out.println("  → Total: " + String.format("%.1f", (System.nanoTime() - startTime) / 1000000.0) + "ms");
            return video;
        }

        System.out.println("  → Video not found!");
        return null;
    }

    static void invalidateVideo(String videoId) {
        l1Cache.remove(videoId);
        l2Cache.remove(videoId);
        accessCounts.remove(videoId);
        System.out.println("invalidateVideo(\"" + videoId + "\") → Removed from all cache levels");
    }

    static void getStatistics() {
        int totalHits = l1Hits + l2Hits + l3Hits;
        double l1HitRate = totalHits > 0 ? (l1Hits * 100.0 / totalHits) : 0;
        double l2HitRate = totalHits > 0 ? (l2Hits * 100.0 / totalHits) : 0;
        double l3HitRate = totalHits > 0 ? (l3Hits * 100.0 / totalHits) : 0;
        double avgL1 = l1Hits > 0 ? (totalL1Time / l1Hits / 1000000.0) : 0;
        double avgL2 = l2Hits > 0 ? (totalL2Time / l2Hits / 1000000.0) : 0;
        double avgL3 = l3Hits > 0 ? (totalL3Time / l3Hits / 1000000.0) : 0;
        double overallAvg = totalHits > 0 ? ((totalL1Time + totalL2Time + totalL3Time) / totalHits / 1000000.0) : 0;

        System.out.println("\ngetStatistics() →");
        System.out.println("  L1: Hit Rate " + String.format("%.0f", l1HitRate) + "%, Avg Time: " + String.format("%.1f", avgL1) + "ms (Size: " + l1Cache.size() + "/" + L1_MAX_SIZE + ")");
        System.out.println("  L2: Hit Rate " + String.format("%.0f", l2HitRate) + "%, Avg Time: " + String.format("%.1f", avgL2) + "ms (Size: " + l2Cache.size() + "/" + L2_MAX_SIZE + ")");
        System.out.println("  L3: Hit Rate " + String.format("%.0f", l3HitRate) + "%, Avg Time: " + String.format("%.1f", avgL3) + "ms (Size: " + database.size() + ")");
        System.out.println("  Overall: Avg Time: " + String.format("%.1f", overallAvg) + "ms");
    }

    static void addToDatabase(String videoId, String title, int sizeMB) {
        database.put(videoId, new VideoData(videoId, title, sizeMB));
    }

    public static void main(String[] args) {
        System.out.println("=== Multi-Level Cache System ===\n");

        addToDatabase("video_001", "Action Movie 1", 2000);
        addToDatabase("video_002", "Comedy Show", 1500);
        addToDatabase("video_003", "Documentary", 3000);
        addToDatabase("video_004", "Music Concert", 2500);
        addToDatabase("video_005", "TV Series Ep1", 800);
        addToDatabase("video_006", "TV Series Ep2", 800);
        addToDatabase("video_007", "Animation Movie", 1800);
        addToDatabase("video_008", "Sports Highlight", 500);
        addToDatabase("video_009", "Tutorial Video", 400);
        addToDatabase("video_010", "News Clip", 200);
        System.out.println("Database loaded with " + database.size() + " videos.\n");

        getVideo("video_001");
        System.out.println();
        getVideo("video_001");
        System.out.println();
        getVideo("video_001");
        System.out.println();
        getVideo("video_001");
        System.out.println();

        getVideo("video_002");
        System.out.println();
        getVideo("video_003");
        System.out.println();
        getVideo("video_004");
        System.out.println();

        getVideo("video_002");
        getVideo("video_002");
        System.out.println();

        getVideo("video_005");
        getVideo("video_005");
        getVideo("video_005");
        System.out.println();

        getVideo("video_006");
        getVideo("video_006");
        getVideo("video_006");
        System.out.println();

        System.out.println("--- Cache Invalidation ---");
        invalidateVideo("video_001");
        System.out.println();
        getVideo("video_001");
        System.out.println();

        getStatistics();
    }
}
