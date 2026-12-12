// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.repository;

import com.cty.campusshop.entity.OrderStatus;
import com.cty.campusshop.entity.ShopOrder;
import com.cty.campusshop.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {
    List<ShopOrder> findByUserOrderByCreatedAtDesc(User user);
    List<ShopOrder> findAllByOrderByCreatedAtDesc();
    List<ShopOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    List<ShopOrder> findByStatusInOrderByPaidAtDesc(Collection<OrderStatus> statuses);

    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Optional<ShopOrder> findWithItemsById(Long id);

    @Query("""
            select o from ShopOrder o
            where o.user = :user and o.id = :id
            """)
    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Optional<ShopOrder> findOwnedOrder(@Param("id") Long id, @Param("user") User user);
}
