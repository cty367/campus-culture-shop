// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.config;

import com.cty.campusshop.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute("loginUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin") && !user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "无权访问管理端");
            return false;
        }
        return true;
    }
}
