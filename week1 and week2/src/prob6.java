import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.time.Instant;

class TokenBucket {
    private final int maxTokens;
    private final double refillRatePerSecond;
    private double tokens;
    private long lastRefillTime;

    public TokenBucket(int maxTokens, int refillRatePerHour) {
        this.maxTokens = maxTokens;
        this.refillRatePerSecond = (double) refillRatePerHour / 3600.0;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    public synchronized boolean tryConsume(int amount) {
        refill();
        if (tokens >= amount) {
            tokens -= amount;
            return true;
        }
        return false;
    }

    public synchronized double getRemainingTokens() {
        refill();
        return tokens;
    }

    private void refill() {
        long now = System.currentTimeMillis();
        double elapsedSeconds = (now - lastRefillTime) / 1000.0;
        tokens = Math.min(maxTokens, tokens + elapsedSeconds * refillRatePerSecond);
        lastRefillTime = now;
    }

    public long getResetTimeSeconds() {
        long now = System.currentTimeMillis();
        double missingTokens = maxTokens - tokens;
        return Instant.ofEpochMilli(now).getEpochSecond() + (long)(missingTokens / refillRatePerSecond);
    }
}

public class prob6 {

    private final ConcurrentHashMap<String, TokenBucket> clientBuckets;
    private final int MAX_REQUESTS_PER_HOUR = 1000;

    public prob6() {
        clientBuckets = new ConcurrentHashMap<>();
    }

    public String checkRateLimit(String clientId) {
        clientBuckets.putIfAbsent(clientId, new TokenBucket(MAX_REQUESTS_PER_HOUR, MAX_REQUESTS_PER_HOUR));
        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket.tryConsume(1)) {
            return "Allowed (" + (int)bucket.getRemainingTokens() + " requests remaining)";
        } else {
            long retryAfter = bucket.getResetTimeSeconds() - Instant.now().getEpochSecond();
            return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
        }
    }

    public String getRateLimitStatus(String clientId) {
        clientBuckets.putIfAbsent(clientId, new TokenBucket(MAX_REQUESTS_PER_HOUR, MAX_REQUESTS_PER_HOUR));
        TokenBucket bucket = clientBuckets.get(clientId);
        int used = MAX_REQUESTS_PER_HOUR - (int)bucket.getRemainingTokens();
        long reset = bucket.getResetTimeSeconds();
        return "{used: " + used + ", limit: " + MAX_REQUESTS_PER_HOUR + ", reset: " + reset + "}";
    }

    public static void main(String[] args) throws InterruptedException {
        prob6 rateLimiter = new prob6();

        String clientId = "abc123";

        System.out.println(rateLimiter.checkRateLimit(clientId));
        System.out.println(rateLimiter.checkRateLimit(clientId));
        System.out.println(rateLimiter.checkRateLimit(clientId));

        System.out.println(rateLimiter.getRateLimitStatus(clientId));
    }
}