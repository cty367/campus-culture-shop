package com.cty.campusshop.service;

import com.cty.campusshop.entity.*;
import com.cty.campusshop.repository.CartItemRepository;
import com.cty.campusshop.repository.ShopOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final ShopOrderRepository orderRepository;
    private final CartItemRepository cartRepository;
    private final LogService logService;
    private final MailService mailService;

    public OrderService(ShopOrderRepository orderRepository, CartItemRepository cartRepository,
                        LogService logService, MailService mailService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.logService = logService;
        this.mailService = mailService;
    }

    public List<ShopOrder> userOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public ShopOrder ownedOrder(User user, Long orderId) {
        return orderRepository.findOwnedOrder(orderId, user)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在或无权查看"));
    }

    public ShopOrder orderDetail(Long orderId) {
        return orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
    }

    public List<ShopOrder> adminOrders(OrderStatus status) {
        return status == null ? orderRepository.findAllByOrderByCreatedAtDesc()
                : orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    // AI 生成：提交订单时的收货信息校验、库存扣减、金额计算和购物车清理逻辑。
    @Transactional
    public ShopOrder checkout(User user, String receiverName, String receiverPhone, String address) {
        if (receiverName == null || receiverName.isBlank()
                || receiverPhone == null || !receiverPhone.matches("[0-9+ -]{5,20}")
                || address == null || address.trim().length() < 5) {
            throw new IllegalArgumentException("请完整填写收货人、有效电话和详细地址");
        }
        List<CartItem> cartItems = cartRepository.findByUserOrderByIdDesc(user);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("购物车为空，不能提交订单");
        }

        ShopOrder order = new ShopOrder();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        order.setUser(user);
        order.setReceiverName(receiverName.trim());
        order.setReceiverPhone(receiverPhone.trim());
        order.setAddress(address.trim());
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();
            if (product.isDeleted() || !product.isActive() || product.getStock() < quantity) {
                throw new IllegalStateException("商品“" + product.getName() + "”已下架或库存不足");
            }
            product.setStock(product.getStock() - quantity);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(quantity);
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            item.setSubtotal(subtotal);
            order.addItem(item);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
        ShopOrder saved = orderRepository.save(order);
        cartRepository.deleteByUser(user);
        logService.record(user, LogAction.CREATE_ORDER, null, "提交订单 " + saved.getOrderNo());
        return saved;
    }

    @Transactional
    public void pay(User user, Long orderId) {
        ShopOrder order = ownedOrder(user, orderId);
        requireStatus(order, OrderStatus.PENDING_PAYMENT);
        order.setStatus(OrderStatus.PAID);
        order.setPaidAt(LocalDateTime.now());
        orderRepository.save(order);
        logService.record(user, LogAction.PAY, null, "模拟支付订单 " + order.getOrderNo());
    }

    @Transactional
    public void cancelOwn(User user, Long orderId) {
        ShopOrder order = ownedOrder(user, orderId);
        requireStatus(order, OrderStatus.PENDING_PAYMENT);
        cancel(order);
        logService.record(user, LogAction.CANCEL, null, "顾客取消订单 " + order.getOrderNo());
    }

    @Transactional
    public void cancelByAdmin(Long orderId) {
        ShopOrder order = orderDetail(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT && order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException("当前状态不能取消订单");
        }
        cancel(order);
        logService.record(order.getUser(), LogAction.CANCEL, null, "管理员取消订单 " + order.getOrderNo());
    }

    @Transactional
    public void ship(Long orderId) {
        ShopOrder order = orderDetail(orderId);
        requireStatus(order, OrderStatus.PAID);
        mailService.sendShippingEmail(order);
        order.setStatus(OrderStatus.SHIPPED);
        order.setShippedAt(LocalDateTime.now());
        orderRepository.save(order);
        logService.record(order.getUser(), LogAction.SHIP, null, "订单已发货并发送邮件 " + order.getOrderNo());
    }

    @Transactional
    public void confirm(User user, Long orderId) {
        ShopOrder order = ownedOrder(user, orderId);
        requireStatus(order, OrderStatus.SHIPPED);
        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        orderRepository.save(order);
        logService.record(user, LogAction.CONFIRM, null, "确认收货 " + order.getOrderNo());
    }

    private void cancel(ShopOrder order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    private void requireStatus(ShopOrder order, OrderStatus expected) {
        if (order.getStatus() != expected) {
            throw new IllegalStateException("订单当前状态为“" + order.getStatus().getLabel() + "”，不能执行此操作");
        }
    }
}
