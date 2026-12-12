// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.service;

import com.cty.campusshop.entity.CartItem;
import com.cty.campusshop.entity.LogAction;
import com.cty.campusshop.entity.Product;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartItemRepository cartRepository;
    private final ProductService productService;
    private final LogService logService;

    public CartService(CartItemRepository cartRepository, ProductService productService, LogService logService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.logService = logService;
    }

    public List<CartItem> items(User user) {
        return cartRepository.findByUserOrderByIdDesc(user);
    }

    public BigDecimal total(User user) {
        return items(user).stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public void add(User user, Long productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("商品数量至少为 1");
        }
        Product product = productService.availableProduct(productId);
        CartItem item = cartRepository.findByUserAndProduct(user, product).orElseGet(() -> {
            CartItem created = new CartItem();
            created.setUser(user);
            created.setProduct(product);
            created.setQuantity(0);
            return created;
        });
        int newQuantity = item.getQuantity() + quantity;
        if (newQuantity > product.getStock()) {
            throw new IllegalArgumentException("购物车数量超过当前库存");
        }
        item.setQuantity(newQuantity);
        cartRepository.save(item);
        logService.record(user, LogAction.ADD_CART, product, "加入购物车 " + quantity + " 件");
    }

    @Transactional
    public void update(User user, Long itemId, int quantity) {
        CartItem item = cartRepository.findByIdAndUser(itemId, user)
                .orElseThrow(() -> new IllegalArgumentException("购物车商品不存在"));
        if (quantity < 1 || quantity > item.getProduct().getStock()) {
            throw new IllegalArgumentException("数量须大于 0 且不能超过库存");
        }
        item.setQuantity(quantity);
        cartRepository.save(item);
    }

    @Transactional
    public void remove(User user, Long itemId) {
        CartItem item = cartRepository.findByIdAndUser(itemId, user)
                .orElseThrow(() -> new IllegalArgumentException("购物车商品不存在"));
        cartRepository.delete(item);
    }
}
