package com.shopnest.filters;

import com.shopnest.models.User;
import com.shopnest.utils.JwtUtil;
import com.shopnest.utils.RedisUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import redis.clients.jedis.Jedis;

import java.io.IOException;

@WebFilter("/api/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String method = req.getMethod();


        if (("GET".equalsIgnoreCase(method)
                && (uri.contains("/api/products") || uri.contains("/api/reviews")))
                || uri.contains("/api/register")
                || uri.contains("/api/login")) {

            chain.doFilter(request, response);
            return;
        }




        try (Jedis jedis = RedisUtil.getJedis()) {

            String clientIp = req.getRemoteAddr();
            String key = "rate:limit:" + clientIp;

            if (jedis.incr(key) > 100) {
                res.setStatus(429);
                res.setContentType("application/json");
                res.getWriter().write("{\"error\": \"Too many requests\"}");
                return;
            }

            if (jedis.ttl(key) == -1) {
                jedis.expire(key, 60);
            }

        } catch (Exception e) {
            System.err.println("Redis Error: " + e.getMessage());
        }

        // AUTH (Session OR JWT)


        User user = null;


        HttpSession session = req.getSession(false);
        if (session != null) {
            user = (User) session.getAttribute("user");
        }


        if (user == null) {

            String authHeader = req.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {

                try {
                    String token = authHeader.substring(7);

                    String email = JwtUtil.validateAndGetEmail(token);
                    String role = JwtUtil.getRole(token);

                    user = new User();
                    user.setEmail(email);
                    user.setRole(role);

                } catch (Exception e) {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"error\": \"Invalid or expired token\"}");
                    return;
                }
            }
        }


        if (user == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\": \"Login required\"}");
            return;
        }




        if (uri.contains("/api/admin")) {

            if (!"ADMIN".equals(user.getRole())) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.setContentType("application/json");
                res.getWriter().write("{\"error\": \"Admin access only\"}");
                return;
            }
        }


        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void destroy() {}
}