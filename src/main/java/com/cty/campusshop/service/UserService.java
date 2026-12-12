// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.service;

import com.cty.campusshop.entity.Role;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> allUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    @Transactional
    public void setCustomerEnabled(Long operatorId, Long customerId, boolean enabled) {
        if (operatorId.equals(customerId)) {
            throw new IllegalArgumentException("不能修改当前登录账号的状态");
        }
        User user = get(customerId);
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("这里只能修改顾客账号");
        }
        user.setEnabled(enabled);
        userRepository.save(user);
    }
}
