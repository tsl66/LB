package com.library.interceptor;

import com.alibaba.fastjson.JSON;
import com.library.common.Result;
import com.library.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, 401, "未登录");
            return false;
        }

        String token = authHeader.substring(7);
        if (!JwtUtil.isTokenValid(token)) {
            sendError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        request.setAttribute("userId", JwtUtil.getUserId(token));
        request.setAttribute("role", JwtUtil.getRole(token));
        return true;
    }

    private void sendError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(Result.error(code, message)));
    }
}
