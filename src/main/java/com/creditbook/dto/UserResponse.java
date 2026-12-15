package com.creditbook.dto;
import com.creditbook.entity.Role;
import com.creditbook.entity.User;
import com.creditbook.security.AuthUser;
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        Long branchId,
        String branchName,
        boolean active) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                u.getBranch() == null ? null : u.getBranch().getId(),
                u.getBranch() == null ? null : u.getBranch().getName(),
                u.isActive());
    }

    public static UserResponse from(AuthUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getUsername(), u.getRole(),
                u.getBranchId(), u.getBranchName(), u.isEnabled());
    }
}