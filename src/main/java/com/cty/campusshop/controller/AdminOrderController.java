// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.entity.OrderStatus;
import com.cty.campusshop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.adminOrders(status));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("status", status);
        return "admin/orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.orderDetail(id));
        return "admin/orders/detail";
    }

    @PostMapping("/{id}/ship")
    public String ship(@PathVariable Long id) {
        orderService.ship(id);
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        orderService.cancelByAdmin(id);
        return "redirect:/admin/orders/" + id;
    }
}
