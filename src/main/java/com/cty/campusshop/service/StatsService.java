// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.service;

import com.cty.campusshop.entity.OrderItem;
import com.cty.campusshop.entity.OrderStatus;
import com.cty.campusshop.entity.ShopOrder;
import com.cty.campusshop.repository.ShopOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class StatsService {
    private final ShopOrderRepository orderRepository;

    public StatsService(ShopOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public SalesStats buildStats() {
        List<ShopOrder> orders = orderRepository.findByStatusInOrderByPaidAtDesc(
                List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED));
        BigDecimal revenue = BigDecimal.ZERO;
        int units = 0;
        Map<LocalDate, BigDecimal> dailyRevenue = new TreeMap<>();
        Map<LocalDate, Integer> dailyOrders = new TreeMap<>();
        Map<String, Integer> productUnits = new TreeMap<>();
        Map<String, BigDecimal> productRevenue = new TreeMap<>();

        for (ShopOrder order : orders) {
            revenue = revenue.add(order.getTotalAmount());
            LocalDate day = order.getPaidAt().toLocalDate();
            dailyOrders.merge(day, 1, Integer::sum);
            dailyRevenue.merge(day, order.getTotalAmount(), BigDecimal::add);
            for (OrderItem item : order.getItems()) {
                units += item.getQuantity();
                productUnits.merge(item.getProductName(), item.getQuantity(), Integer::sum);
                productRevenue.merge(item.getProductName(), item.getSubtotal(), BigDecimal::add);
            }
        }

        List<DailyRow> daily = dailyOrders.keySet().stream()
                .map(day -> new DailyRow(day, dailyOrders.get(day), dailyRevenue.get(day)))
                .toList();
        List<ProductRow> products = productUnits.keySet().stream()
                .map(name -> new ProductRow(name, productUnits.get(name), productRevenue.get(name)))
                .sorted(Comparator.comparingInt(ProductRow::quantity).reversed())
                .toList();
        return new SalesStats(orders.size(), revenue, units, daily, products);
    }

    public record SalesStats(long orderCount, BigDecimal revenue, int units,
                             List<DailyRow> daily, List<ProductRow> products) { }
    public record DailyRow(LocalDate date, int orderCount, BigDecimal revenue) { }
    public record ProductRow(String name, int quantity, BigDecimal revenue) { }
}
