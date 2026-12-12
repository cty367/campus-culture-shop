// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.ShopOrder;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.service.AuthService;
import com.cty.campusshop.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public String create(@RequestParam String receiverName, @RequestParam String receiverPhone,
                         @RequestParam String address, HttpSession session) {
        ShopOrder order = orderService.checkout(currentUser(session), receiverName, receiverPhone, address);
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        model.addAttribute("orders", orderService.userOrders(currentUser(session)));
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("order", orderService.ownedOrder(currentUser(session), id));
        return "orders/detail";
    }

    @PostMapping("/{id}/pay")
    public String pay(@PathVariable Long id, HttpSession session) {
        orderService.pay(currentUser(session), id);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        orderService.cancelOwn(currentUser(session), id);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, HttpSession session) {
        orderService.confirm(currentUser(session), id);
        return "redirect:/orders/" + id;
    }

    private User currentUser(HttpSession session) {
        return authService.currentUser((SessionUser) session.getAttribute("loginUser"));
    }
}
