// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.service;

import com.cty.campusshop.entity.Product;
import com.cty.campusshop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> search(String keyword, String category) {
        String word = keyword == null ? "" : keyword.trim();
        String type = category == null ? "" : category.trim();
        return productRepository.searchAvailable(word, type);
    }

    public List<String> categories() {
        return productRepository.findCategories();
    }

    public Product availableProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("商品不存在"));
        if (!product.isActive()) {
            throw new IllegalArgumentException("商品已下架");
        }
        return product;
    }

    public Product anyProduct(Long id) {
        return productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("商品不存在"));
    }

    public List<Product> adminList() {
        return productRepository.findByDeletedFalseOrderByIdDesc();
    }

    @Transactional
    public Product create(Product input) {
        validate(input);
        Product product = new Product();
        copyFields(input, product);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product input) {
        validate(input);
        Product product = anyProduct(id);
        copyFields(input, product);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = anyProduct(id);
        product.setDeleted(true);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public void toggleActive(Long id) {
        Product product = anyProduct(id);
        product.setActive(!product.isActive());
        productRepository.save(product);
    }

    private void validate(Product product) {
        if (product.getName() == null || product.getName().trim().length() < 2) {
            throw new IllegalArgumentException("商品名称至少为 2 个字符");
        }
        if (product.getCategory() == null || product.getCategory().isBlank()) {
            throw new IllegalArgumentException("商品分类不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("商品价格必须大于 0");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("库存不能小于 0");
        }
    }

    private void copyFields(Product input, Product target) {
        target.setName(input.getName().trim());
        target.setCategory(input.getCategory().trim());
        target.setDescription(input.getDescription() == null ? "" : input.getDescription().trim());
        target.setPrice(input.getPrice());
        target.setStock(input.getStock());
        target.setImageUrl(input.getImageUrl() == null || input.getImageUrl().isBlank()
                ? "/images/products/default.svg" : input.getImageUrl().trim());
    }
}
