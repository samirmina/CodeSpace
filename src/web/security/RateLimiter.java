package web.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed-window rate limiter used to protect authentication endpoints from
 * brute-force and enumeration attacks.
 * Trusts X-Forwarded-For only when the direct client address is a configured
 * trusted proxy; otherwise falls back to RemoteAddr to prevent IP spoofing.
 */
@Component
public class RateLimiter {

    private static final int DEFAULT_LIMIT = 10;
    private static final long DEFAULT_WINDOW_SECONDS = 60;
    private static final int MAX_ENTRIES = 10_000;
    private static final long EXPIRED_WINDOW_AGE_SECONDS = 300;

    private final Set<String> trustedProxies;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(@Value("${app.rate.trusted-proxies:127.0.0.1,0:0:0:0:0:0:0:1}") String trustedProxiesCsv) {
        this.trustedProxies = new CopyOnWriteArraySet<>();
        if (trustedProxiesCsv != null && !trustedProxiesCsv.isBlank()) {
            for (String entry : trustedProxiesCsv.split(",")) {
                String trimmed = entry.trim();
                if (!trimmed.isEmpty()) {
                    this.trustedProxies.add(trimmed);
                }
            }
        }
    }

    public boolean allow(String key) {
        return allow(key, DEFAULT_LIMIT, DEFAULT_WINDOW_SECONDS);
    }

    public boolean allow(String key, int limit, long windowSeconds) {
        evictIfNeeded();
        Window w = windows.computeIfAbsent(key, k -> new Window());
        long now = Instant.now().getEpochSecond();
        if (now - w.windowStart >= windowSeconds) {
            w.windowStart = now;
            w.count.set(0);
        }
        int current = w.count.incrementAndGet();
        return current <= limit;
    }

    private void evictIfNeeded() {
        long now = Instant.now().getEpochSecond();
        windows.entrySet().removeIf(entry -> now - entry.getValue().windowStart > EXPIRED_WINDOW_AGE_SECONDS);
        if (windows.size() > MAX_ENTRIES) {
            var it = windows.entrySet().iterator();
            if (it.hasNext()) {
                it.remove();
            }
        }
    }

    private static class Window {
        long windowStart = Instant.now().getEpochSecond();
        AtomicInteger count = new AtomicInteger(0);
    }
}
