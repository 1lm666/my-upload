package com.lm.blogmanagement.interceptors;

import com.lm.blogmanagement.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class UserInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token =request.getHeader("Authorization");
        try{
            String type = JwtUtil.getType(token);
            if (!"user".equals(type)) {
                response.setStatus(401);
                return false;
            }
            return true;
        }catch (Exception e){
            response.setStatus(401);
            return false;
        }
    }
}
