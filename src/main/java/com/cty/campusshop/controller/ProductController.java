// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.controller;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.LogAction;
import com.cty.campusshop.entity.Product;
import com.cty.campusshop.service.AuthService;
import com.cty.campusshop.service.LogService;
import com.cty.campusshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductController {
    private final ProductService productService;
    private final AuthService authService;
    private final LogService logService;

    public ProductController(ProductService productService, AuthService authService, LogService logService) {
        this.productService = productService;
        this.authService = authService;
        this.logService = logService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }

    @GetMapping("/products")
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("products", productService.search(keyword, category));
        model.addAttribute("categories", productService.categories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        return "products/list";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Product product = productService.availableProduct(id);
        SessionUser sessionUser = (SessionUser) session.getAttribute("loginUser");
        if (sessionUser != null) {
            logService.record(authService.currentUser(sessionUser), LogAction.BROWSE, product,
                    "浏览商品 " + product.getName());
        }
        model.addAttribute("product", product);
        return "products/detail";
    }
}
