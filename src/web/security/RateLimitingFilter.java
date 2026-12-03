package web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Rate-limits authentication-sensitive endpoints to mitigate brute-force and
 * enumeration attacks against OAuth2 login and session endpoints.
 * Trusts X-Forwarded-For only when the direct client address is a configured
 * trusted proxy; otherwise falls back to RemoteAddr to prevent IP spoofing.
 */
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;
    private final Set<String> trustedProxies;

    public RateLimitingFilter(RateLimiter rateLimiter,
                              @Value("${app.rate.trusted-proxies:127.0.0.1,0:0:0:0:0:0:0:1}") String trustedProxiesCsv) {
        this.rateLimiter = rateLimiter;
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

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        // Always filter auth endpoints and state-changing mutations.
        if (path.startsWith("/login")
            || path.startsWith("/oauth2/")
            || path.equals("/logout")
            || method.equals("POST")
            || method.equals("PUT")
            || method.equals("DELETE")
            || method.equals("PATCH")) {
            return false;
        }
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = resolveClientIp(request);
        String key = "rate:" + clientIp;

        if (!rateLimiter.allow(key)) {
            response.setStatus(429);
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write(
                "<html><body><h2>Too many requests</h2><p>Please try again later.</p></body></html>");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (remote == null) {
            return "unknown";
        }
        // Only trust X-Forwarded-For when the direct client is a known proxy.
        // Otherwise an attacker can spoof XFF to bypass per-IP rate limits.
        if (isTrustedProxy(remote)) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isEmpty()) {
                return xff.split(",")[0].trim();
            }
        }
        return remote;
    }

    private boolean isTrustedProxy(String remote) {
        if (trustedProxies.contains(remote)) {
            return true;
        }
        try {
            InetAddress addr = InetAddress.getByName(remote);
            return addr.isAnyLocalAddress() || addr.isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
