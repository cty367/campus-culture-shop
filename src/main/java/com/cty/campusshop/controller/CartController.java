// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.service.AuthService;
import com.cty.campusshop.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {
    private final CartService cartService;
    private final AuthService authService;

    public CartController(CartService cartService, AuthService authService) {
        this.cartService = cartService;
        this.authService = authService;
    }

    @GetMapping
    public String view(HttpSession session, Model model) {
        User user = currentUser(session);
        model.addAttribute("items", cartService.items(user));
        model.addAttribute("total", cartService.total(user));
        return "cart/view";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity,
                      HttpSession session) {
        cartService.add(currentUser(session), productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/{itemId}/update")
    public String update(@PathVariable Long itemId, @RequestParam int quantity, HttpSession session) {
        cartService.update(currentUser(session), itemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/{itemId}/delete")
    public String delete(@PathVariable Long itemId, HttpSession session) {
        cartService.remove(currentUser(session), itemId);
        return "redirect:/cart";
    }

    private User currentUser(HttpSession session) {
        return authService.currentUser((SessionUser) session.getAttribute("loginUser"));
    }
}
