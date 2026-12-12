package com.cty.campusshop.service;

import com.cty.campusshop.dto.SessionUser;
import com.cty.campusshop.entity.LogAction;
import com.cty.campusshop.entity.Role;
import com.cty.campusshop.entity.User;
import com.cty.campusshop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LogService logService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, LogService logService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.logService = logService;
    }

    // AI 辅助生成：注册校验与 BCrypt 密码哈希，需结合测试复核边界条件。
    @Transactional
    public User register(String username, String email, String password, String confirmPassword) {
        String name = username == null ? "" : username.trim();
        String mail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!name.matches("[A-Za-z0-9_\\u4e00-\\u9fa5]{3,20}")) {
            throw new IllegalArgumentException("用户名需为 3～20 位字母、数字、下划线或中文");
        }
        if (!mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("请输入有效的电子邮箱");
        }
        if (password == null || password.length() < 6 || password.length() > 72) {
            throw new IllegalArgumentException("密码长度须为 6～72 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (userRepository.existsByUsername(name)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (userRepository.existsByEmail(mail)) {
            throw new IllegalArgumentException("邮箱已被注册");
        }
        User user = new User();
        user.setUsername(name);
        user.setEmail(mail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.CUSTOMER);
        User saved = userRepository.save(user);
        logService.record(saved, LogAction.REGISTER, null, "新用户注册");
        return saved;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (!user.isEnabled() || !passwordEncoder.matches(password == null ? "" : password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误，或账号已停用");
        }
        logService.record(user, LogAction.LOGIN, null, "登录成功");
        return user;
    }

    public SessionUser toSessionUser(User user) {
        return new SessionUser(user.getId(), user.getUsername(), user.getRole());
    }

    public User currentUser(SessionUser sessionUser) {
        if (sessionUser == null) {
            throw new IllegalStateException("请先登录");
        }
        User user = userRepository.findById(sessionUser.id())
                .orElseThrow(() -> new IllegalStateException("账号不存在，请重新登录"));
        if (!user.isEnabled()) {
            throw new IllegalStateException("账号已停用");
        }
        return user;
    }
}
