package com.gdou.interceptor;

import com.gdou.util.JwtUtil;
import com.gdou.util.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
// Bean，才能被 WebConfig 注入注册
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;
    // 注入工具类，用来解析 token

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 跨域预检请求（浏览器 OPTIONS）直接放行，不校验 token

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        //1.取请求头 Authorization: Bearer xxx，解析后放进 UserContext
        String token = request.getHeader("Authorization");// 从 Header 拿令牌
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // 去掉 "Bearer " 前缀（7 个字符），只留纯 token
        }
        if (StringUtils.hasText(token)) {
            // token 非空才尝试解析
            try {
                Claims c = jwtUtil.parseClaims(token);
                // 解析：验签失败/过期会抛异常
                UserContext.set(
                        // 把当前用户存进 ThreadLocal，后面 Service 能取到
                        c.get("userId", Number.class).longValue(),
                        // 取 userId，转 Long
                        c.get("role", String.class));
                       // 取 role（user/admin）
            } catch (Exception ignored) {
                /* token 无效或过期，什么都不做，下面按"未登录"处理 */ }
        }

        //2.公开接口放行：这些地址不需要登录也能访问
        String path = request.getRequestURI();
        // 当前请求路径，如 /book/list
        if (isPublic(path)) return true;

        //3.受保护接口没登录 -> 返回 401，中断请求
        if (UserContext.getUserId() == null) {
            response.setStatus(401);
            // HTTP 状态码 401 = 未授权
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\"}");
            // 手写 JSON 响应体
            return false;
            // false = 不放行，后面的 Controller 不执行
        }

        //4.管理端接口（/admin/ 开头）必须是 admin 角色 -> 否则 403
        if (path.startsWith("/admin/") && !UserContext.isAdmin()) {
            response.setStatus(403);
            // HTTP 状态码 403 = 禁止访问
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"没有权限访问\"}");
            return false;
        }
        return true;
        // 通过校验，放行到 Controller
    }

    /**
     * 判断是不是公开接口（不用登录就能访问）
     */
    private boolean isPublic(String path) {
        return path.equals("/error")// Spring 错误页
                || path.equals("/user/login")
                // 登录
                || path.equals("/user/register")
                // 注册
                || path.startsWith("/comment/list")
                // 图书相关（列表/详情/热门）
                || path.startsWith("/category/")
                // 分类列表
                || path.startsWith("/file/");
        // 文件上传
        // 注意：/cart、/address、/user/info 等不在这里 -> 必须登录才能访问
    }
}
