// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.repository;

import com.cty.campusshop.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where p.deleted = false and p.active = true
              and (:keyword = '' or lower(p.name) like lower(concat('%', :keyword, '%')))
              and (:category = '' or p.category = :category)
            order by p.id desc
            """)
    List<Product> searchAvailable(@Param("keyword") String keyword,
                                  @Param("category") String category);

    @Query("select distinct p.category from Product p where p.deleted = false order by p.category")
    List<String> findCategories();

    List<Product> findByDeletedFalseOrderByIdDesc();

    Optional<Product> findByIdAndDeletedFalse(Long id);
}
