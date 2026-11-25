package com.opinion.interceptor;

import com.alibaba.fastjson.JSON;
import com.opinion.common.Result;
import com.opinion.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录拦截器
 * 验证请求中的JWT令牌，确保用户已登录
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头获取JWT令牌
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证令牌
        if (token == null || token.isEmpty()) {
            sendError(response, 401, "未登录或登录已过期");
            return false;
        }

        try {
            // 解析JWT令牌，提取用户信息
            Claims claims = jwtUtil.parseToken(token);
            Long userId = Long.parseLong(claims.getSubject());
            String username = claims.get("username", String.class);
            // 将用户信息存入请求属性，供Controller使用
            String roleKey = claims.get("roleKey") != null ? claims.get("roleKey", String.class) : "";
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("roleKey", roleKey);
            return true;
        } catch (Exception e) {
            sendError(response, 401, "登录已过期，请重新登录");
            return false;
        }
    }

    /**
     * 向客户端发送错误响应
     */
    private void sendError(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        Result<?> result = Result.error(code, message);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
