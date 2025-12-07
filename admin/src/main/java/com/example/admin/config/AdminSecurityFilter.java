package com.example.admin.config;

import com.example.admin.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AdminSecurityFilter implements Filter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI();

        // 1. ALLOW PUBLIC ACCESS:
        // - Login page (/admin/login)
        // - Static resources (css, js, images, uploads)
        // - User API (if any)
        if (path.equals("/admin/login") ||
                path.startsWith("/css") ||
                path.startsWith("/js") ||
                path.startsWith("/uploads") ||
                path.startsWith("/images")) {

            chain.doFilter(request, response); // Go ahead
            return;
        }

        // 2. PROTECT ADMIN ROUTES:
        // If URL starts with "/admin", we must check for Token
        if (path.startsWith("/admin")) {

            String token = null;

            // Search for "Authorization" cookie
            if (req.getCookies() != null) {
                for (Cookie cookie : req.getCookies()) {
                    if ("Authorization".equals(cookie.getName())) {
                        token = cookie.getValue();
                        break;
                    }
                }
            }

            // Validate Token
            if (token != null && jwtUtil.validateToken(token)) {
                // Token is valid -> Allow access
                chain.doFilter(request, response);
            } else {
                // Token missing or invalid -> Redirect to Login
                System.out.println("⛔ UNAUTHORIZED ACCESS BLOCKED: " + path);
                res.sendRedirect("/admin/login");
            }
        } else {
            // For non-admin pages (User website later), just allow
            chain.doFilter(request, response);
        }
    }
}