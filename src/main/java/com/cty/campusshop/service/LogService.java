// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.service;

import com.cty.campusshop.entity.LogAction;
import com.cty.campusshop.entity.Product;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.entity.UserLog;
import com.cty.campusshop.repository.UserLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {
    private final UserLogRepository logRepository;

    public LogService(UserLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public void record(User user, LogAction action, Product product, String detail) {
        UserLog log = new UserLog();
        log.setUser(user);
        log.setAction(action);
        log.setProduct(product);
        log.setDetail(detail);
        logRepository.save(log);
    }

    public List<UserLog> recentLogs() {
        return logRepository.findTop200ByOrderByCreatedAtDesc();
    }

    public List<UserLog> userLogs(User user) {
        return logRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
