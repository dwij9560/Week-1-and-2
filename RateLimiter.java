import java.util.*;
public class RateLimiter {
    static class TokenBucket {
        int tokens;
        int maxTokens;
        double refillRate; // tokens per second
        long lastRefillTime;
        TokenBucket(int maxTokens, double refillRate) {
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.tokens = maxTokens;
            this.lastRefillTime = System.currentTimeMillis();
        }
        void refill() {
            long now = System.currentTimeMillis();
            double seconds = (now - lastRefillTime) / 1000.0;
            int refillTokens = (int) (seconds * refillRate);
            if (refillTokens > 0) {
                tokens = Math.min(maxTokens, tokens + refillTokens);
                lastRefillTime = now;
            }
        }
    }
    private HashMap<String, TokenBucket> clients = new HashMap<>();
    private static final int LIMIT = 1000;
    private static final double REFILL_RATE = 1000.0 / 3600.0; // per hour
    public synchronized void checkRateLimit(String clientId) {
        clients.putIfAbsent(clientId,
                new TokenBucket(LIMIT, REFILL_RATE));
        TokenBucket bucket = clients.get(clientId);
        bucket.refill();
        if (bucket.tokens > 0) {
            bucket.tokens--;
            System.out.println("Allowed (" + bucket.tokens + " requests remaining)");
        }
        else {
            long retryAfter = (long) (1 / REFILL_RATE);
            System.out.println("Denied (0 requests remaining, retry after " + retryAfter + "s)");
        }
    }
    public void getRateLimitStatus(String clientId) {
        TokenBucket bucket = clients.get(clientId);
        if (bucket == null) {
            System.out.println("Client not found");
            return;
        }
        int used = bucket.maxTokens - bucket.tokens;
        System.out.println("{used: " + used + ", limit: " + bucket.maxTokens + ", remaining: " + bucket.tokens + "}");
    }
    public static void main(String[] args) {
        RateLimiter limiter = new RateLimiter();
        limiter.checkRateLimit("abc123");
        limiter.checkRateLimit("abc123");
        limiter.checkRateLimit("abc123");
        limiter.getRateLimitStatus("abc123");
    }
}