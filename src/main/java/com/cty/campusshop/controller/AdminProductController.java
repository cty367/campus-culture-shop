// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.entity.Product;
import com.cty.campusshop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminProductController {
    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String adminHome() {
        return "redirect:/admin/products";
    }

    @GetMapping("/products")
    public String list(Model model) {
        model.addAttribute("products", productService.adminList());
        return "admin/products/list";
    }

    @GetMapping("/products/new")
    public String createPage(Model model) {
        model.addAttribute("product", new Product());
        return "admin/products/form";
    }

    @GetMapping("/products/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.anyProduct(id));
        return "admin/products/form";
    }

    @PostMapping("/products/save")
    public String save(@RequestParam(required = false) Long id, @ModelAttribute Product product) {
        if (id == null) {
            productService.create(product);
        } else {
            productService.update(id, product);
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/toggle")
    public String toggle(@PathVariable Long id) {
        productService.toggleActive(id);
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }
}
