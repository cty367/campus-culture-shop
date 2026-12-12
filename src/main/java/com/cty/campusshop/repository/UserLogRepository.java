// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.repository;

import com.cty.campusshop.entity.User;
import com.cty.campusshop.entity.UserLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserLogRepository extends JpaRepository<UserLog, Long> {
    List<UserLog> findTop200ByOrderByCreatedAtDesc();
    List<UserLog> findByUserOrderByCreatedAtDesc(User user);
}
