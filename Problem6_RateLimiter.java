import java.util.HashMap;

public class Problem6_RateLimiter {

    // TokenBucket: tokens, lastRefillTime, maxTokens, refillRate
    static class TokenBucket {
        int tokens;
        long lastRefillTime;
        int maxTokens;
        int refillRate;

        TokenBucket(int maxTokens, int refillRate) {
            this.tokens = maxTokens;
            this.lastRefillTime = System.currentTimeMillis();
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
        }
    }

    // HashMap<clientId, TokenBucket> for client tracking
    static HashMap<String, TokenBucket> clientBuckets = new HashMap<>();
    static int DEFAULT_MAX_TOKENS = 1000;
    static int DEFAULT_REFILL_RATE = 1000;
    static HashMap<String, Integer> totalRequestCounts = new HashMap<>();

    static TokenBucket getBucket(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) {
            bucket = new TokenBucket(DEFAULT_MAX_TOKENS, DEFAULT_REFILL_RATE);
            clientBuckets.put(clientId, bucket);
        }
        return bucket;
    }

    // Sliding window token refill based on elapsed time
    static void refillTokens(TokenBucket bucket) {
        long now = System.currentTimeMillis();
        long elapsedMs = now - bucket.lastRefillTime;
        double tokensToAdd = (elapsedMs * bucket.refillRate) / 3600000.0;
        if (tokensToAdd >= 1) {
            bucket.tokens = Math.min(bucket.maxTokens, bucket.tokens + (int) tokensToAdd);
            bucket.lastRefillTime = now;
        }
    }

    // Atomic operation for thread safety
    static synchronized boolean checkRateLimit(String clientId) {
        TokenBucket bucket = getBucket(clientId);
        refillTokens(bucket);

        totalRequestCounts.put(clientId, totalRequestCounts.getOrDefault(clientId, 0) + 1);

        if (bucket.tokens > 0) {
            bucket.tokens--;
            System.out.println("checkRateLimit(clientId=\"" + clientId
                    + "\") → Allowed (" + bucket.tokens + " requests remaining)");
            return true;
        } else {
            long retryAfterSeconds = (bucket.lastRefillTime + 3600000 - System.currentTimeMillis()) / 1000;
            System.out.println("checkRateLimit(clientId=\"" + clientId
                    + "\") → Denied (0 requests remaining, retry after " + retryAfterSeconds + "s)");
            return false;
        }
    }

    static void getRateLimitStatus(String clientId) {
        TokenBucket bucket = getBucket(clientId);
        refillTokens(bucket);
        int used = bucket.maxTokens - bucket.tokens;
        long resetTime = bucket.lastRefillTime + 3600000;

        System.out.println("getRateLimitStatus(\"" + clientId + "\") → {");
        System.out.println("  used: " + used + ",");
        System.out.println("  limit: " + bucket.maxTokens + ",");
        System.out.println("  remaining: " + bucket.tokens + ",");
        System.out.println("  reset: " + resetTime);
        System.out.println("}");
    }

    public static void main(String[] args) {
        System.out.println("=== Distributed Rate Limiter for API Gateway ===\n");

        checkRateLimit("abc123");
        checkRateLimit("abc123");
        checkRateLimit("abc123");
        System.out.println();

        checkRateLimit("xyz789");
        checkRateLimit("xyz789");
        System.out.println();

        System.out.println("--- Simulating heavy usage for client 'heavy_user' ---");
        DEFAULT_MAX_TOKENS = 10;
        for (int i = 0; i < 12; i++)
            checkRateLimit("heavy_user");
        System.out.println();

        getRateLimitStatus("abc123");
        System.out.println();
        getRateLimitStatus("heavy_user");
        System.out.println();

        System.out.println("--- Performance Benchmark ---");
        DEFAULT_MAX_TOKENS = 1000;
        long startTime = System.nanoTime();
        for (int i = 0; i < 100000; i++) {
            String clientId = "client_" + (i % 1000);
            TokenBucket bucket = getBucket(clientId);
            refillTokens(bucket);
            if (bucket.tokens > 0)
                bucket.tokens--;
        }
        long endTime = System.nanoTime();
        System.out.println("100,000 rate limit checks completed");
        System.out.println("Average time per check: "
                + String.format("%.2f", (endTime - startTime) / 100000.0 / 1000000.0) + "ms");
        System.out.println("Total clients tracked: " + clientBuckets.size());

        System.out.println("\n--- Sample Client Stats ---");
        getRateLimitStatus("abc123");
        getRateLimitStatus("heavy_user");
    }
}
