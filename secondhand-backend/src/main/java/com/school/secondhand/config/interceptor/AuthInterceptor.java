package com.school.secondhand.config.interceptor;

import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.jwt.JwtUtil;
import com.school.secondhand.common.jwt.LoginUser;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

/**
 * 登录与权限拦截器：校验登录态，后台接口校验管理员角色
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /** 公开放行路径（无需登录） */
    private static final List<String> WHITE_LIST = List.of(
            "/auth/login",
            "/auth/register",
            "/category/list",
            "/product/page",
            "/product/{id}",
            "/product/seller/{sellerId}",
            "/message/product/{productId}",
            "/notice/list",
            "/review/user/{userId}",
            "/uploads/**",
            "/error"
    );

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getServletPath();
        String method = request.getMethod();

        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        boolean publicPath = WHITE_LIST.stream().anyMatch(p -> pathMatcher.match(p, path));

        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer ")) ? header.substring(7) : null;
        LoginUser loginUser = token == null ? null : jwtUtil.toLoginUser(token);

        if (publicPath) {
            // 公开接口：若带了有效登录态则写入上下文（用于判断是否已收藏等），不带也放行
            if (loginUser != null) {
                UserContext.set(loginUser);
            }
            return true;
        }

        if (loginUser == null) {
            writeJson(response, 401, "登录已失效，请重新登录");
            return false;
        }

        // 后台接口必须是管理员
        if (path.startsWith("/admin/") && !CommonConstant.ROLE_ADMIN.equals(loginUser.getRole())) {
            writeJson(response, 403, "无管理员权限");
            return false;
        }

        UserContext.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeJson(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.fail(code, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
