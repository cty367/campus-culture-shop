// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。
package com.cty.campusshop.dto;

import com.cty.campusshop.entity.Role;

import java.io.Serializable;

public record SessionUser(Long id, String username, Role role) implements Serializable {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
