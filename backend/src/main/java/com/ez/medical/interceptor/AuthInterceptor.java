package com.ez.medical.interceptor;

import com.ez.medical.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String method = request.getMethod();
        if ("OPTIONS".equals(method)) {
            return true;
        }
        
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "未登录");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }
        
        try {
            if (!jwtUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                Map<String, Object> result = new HashMap<>();
                result.put("code", 401);
                result.put("message", "token无效");
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return false;
            }
            
            Integer userId = jwtUtil.getUserIdFromToken(token);
            String cachedToken = (String) redisTemplate.opsForValue().get("token:" + userId);
            if (cachedToken == null || !cachedToken.equals(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                Map<String, Object> result = new HashMap<>();
                result.put("code", 401);
                result.put("message", "token已过期");
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return false;
            }
            
            request.setAttribute("userId", userId);
            request.setAttribute("role", jwtUtil.getRoleFromToken(token));
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "认证失败");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }
    }
}
