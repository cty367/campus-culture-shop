package com.cty.campusshop.dto;

import com.cty.campusshop.entity.Role;

import java.io.Serializable;

public record SessionUser(Long id, String username, Role role) implements Serializable {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
