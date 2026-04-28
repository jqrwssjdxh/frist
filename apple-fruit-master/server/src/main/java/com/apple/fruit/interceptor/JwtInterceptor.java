package com.apple.fruit.interceptor;

import com.apple.fruit.entity.Admin;
import com.apple.fruit.entity.User;
import com.apple.fruit.mapper.AdminMapper;
import com.apple.fruit.mapper.UserMapper;
import com.apple.fruit.util.JwtUtil;
import com.alibaba.fastjson2.JSON;
import com.apple.fruit.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Value("${jwt.token-name}")
    private String tokenName;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader(tokenName);
        if (!StringUtils.hasText(token)) {
            token = request.getParameter(tokenName);
        }

        if (!StringUtils.hasText(token)) {
            writeUnauthorized(response, "登录已失效，请重新登录");
            return false;
        }

        try {
            if (jwtUtil.isTokenExpired(token)) {
                writeUnauthorized(response, "登录已失效，请重新登录");
                return false;
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);

            // 检查账号是否被禁用
            if ("admin".equals(userType)) {
                Admin admin = adminMapper.selectById(userId);
                if (admin == null || (admin.getStatus() != null && admin.getStatus() == 0)) {
                    writeUnauthorized(response, "该账号已被禁用");
                    return false;
                }
            } else {
                User user = userMapper.selectById(userId);
                if (user == null || (user.getStatus() != null && user.getStatus() == 0)) {
                    writeUnauthorized(response, "该账号已被禁用");
                    return false;
                }
            }

            request.setAttribute("userId", userId);
            request.setAttribute("username", jwtUtil.getUsernameFromToken(token));
            request.setAttribute("userType", userType);
            return true;
        } catch (Exception e) {
            writeUnauthorized(response, "登录已失效，请重新登录");
            return false;
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(Result.fail(402, msg)));
    }
}
