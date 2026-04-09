package com.toolbox.interceptor;

import com.toolbox.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = JwtUtil.parseToken(token, getSecret(request));
                Long userId = claims.get("userId", Long.class);
                request.setAttribute("userId", userId);
                return true;
            } catch (Exception e) {
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"msg\":\"登录已过期\"}");
                return false;
            }
        }
        response.setStatus(401);
        response.getWriter().write("{\"code\":401,\"msg\":\"未登录\"}");
        return false;
    }

    private String getSecret(HttpServletRequest request) {
        return request.getServletContext().getAttribute("jwtSecret") != null
                ? request.getServletContext().getAttribute("jwtSecret").toString()
                : "toolbox-jwt-secret-key-2026";
    }
}
