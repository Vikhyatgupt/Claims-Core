package com.example.backend.auth.service;

import com.example.backend.user.entity.Role;

public record AuthenticatedUser(Long userId, String username, Long companyId, Role role) {
}