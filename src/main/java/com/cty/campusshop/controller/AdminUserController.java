// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.service.LogService;
import com.cty.campusshop.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService userService;
    private final LogService logService;

    public AdminUserController(UserService userService, LogService logService) {
        this.userService = userService;
        this.logService = logService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.allUsers());
        return "admin/users/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        User user = userService.get(id);
        model.addAttribute("customer", user);
        model.addAttribute("logs", logService.userLogs(user));
        return "admin/users/detail";
    }

    @PostMapping("/{id}/enabled")
    public String setEnabled(@PathVariable Long id, @RequestParam boolean enabled, HttpSession session) {
        SessionUser operator = (SessionUser) session.getAttribute("loginUser");
        userService.setCustomerEnabled(operator.id(), id, enabled);
        return "redirect:/admin/users";
    }
}
