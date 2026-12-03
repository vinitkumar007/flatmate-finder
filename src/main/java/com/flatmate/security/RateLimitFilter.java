package com.flatmate.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    private record Window(long start, int count) {}

    private static final long WINDOW_MS = 60_000;
    private static final int AUTH_LIMIT = 10;
    private static final int API_LIMIT = 120;

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String path = req.getRequestURI();
        if (!path.startsWith("/api/")) {
            chain.doFilter(req, res);
            return;
        }

        boolean isAuth = path.startsWith("/api/auth/");
        int limit = isAuth ? AUTH_LIMIT : API_LIMIT;
        String key = req.getRemoteAddr() + (isAuth ? "|auth" : "|api");
        long now = System.currentTimeMillis();

        if (windows.size() > 10_000) {
            windows.clear();
        }

        Window w = windows.merge(key, new Window(now, 1),
                (old, fresh) -> now - old.start() > WINDOW_MS
                        ? new Window(now, 1)
                        : new Window(old.start(), old.count() + 1));

        if (w.count() > limit) {
            res.setStatus(429);
            res.setCharacterEncoding("UTF-8");
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"Bahut zyada requests. Thodi der ruk ke try karo.\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}