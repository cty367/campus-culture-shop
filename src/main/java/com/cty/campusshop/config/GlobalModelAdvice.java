// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.config;

import com.cty.campusshop.dto.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("sessionUser")
    public SessionUser sessionUser(HttpSession session) {
        return (SessionUser) session.getAttribute("loginUser");
    }
}
