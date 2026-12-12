// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.config;

import com.cty.campusshop.entity.Product;
import com.cty.campusshop.entity.Role;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.repository.ProductRepository;
import com.cty.campusshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean demoEnabled;
    private final String adminPassword;
    private final String userPassword;

    public DataInitializer(ProductRepository productRepository, UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${shop.demo.enabled:false}") boolean demoEnabled,
                           @Value("${shop.demo.admin-password:}") String adminPassword,
                           @Value("${shop.demo.user-password:}") String userPassword) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoEnabled = demoEnabled;
        this.adminPassword = adminPassword;
        this.userPassword = userPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedProducts();
        if (demoEnabled) {
            createDemoUsers();
        }
    }

    private void seedProducts() {
        if (productRepository.count() > 0) {
            return;
        }
        addProduct("华工建筑线稿笔记本", "文具", "A5 尺寸，校园建筑线稿封面，适合课堂笔记。",
                "19.90", 80, "/images/products/notebook.svg");
        addProduct("木棉花签字笔", "文具", "0.5 mm 黑色中性笔，木棉花元素笔夹。",
                "6.90", 120, "/images/products/pen.svg");
        addProduct("校园校训帆布包", "生活用品", "米白色帆布材质，可容纳 14 英寸笔记本电脑。",
                "39.90", 45, "/images/products/bag.svg");
        addProduct("校园四季明信片", "文创周边", "一套 8 张，收录校园四季原创插画。",
                "16.80", 60, "/images/products/postcard.svg");
        addProduct("木棉花陶瓷杯", "生活用品", "320 mL 陶瓷杯，适合宿舍和实验室日常使用。",
                "29.90", 35, "/images/products/mug.svg");
        addProduct("学院徽章套装", "文创周边", "一套 3 枚金属徽章，包含校徽与学院主题图案。",
                "25.00", 50, "/images/products/badge.svg");
    }

    private void addProduct(String name, String category, String description,
                            String price, int stock, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setImageUrl(imageUrl);
        productRepository.save(product);
    }

    private void createDemoUsers() {
        if (!adminPassword.isBlank() && !userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@campus.local");
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
        if (!userPassword.isBlank() && !userRepository.existsByUsername("student")) {
            User student = new User();
            student.setUsername("student");
            student.setEmail("student@example.com");
            student.setPasswordHash(passwordEncoder.encode(userPassword));
            student.setRole(Role.CUSTOMER);
            userRepository.save(student);
        }
    }
}
