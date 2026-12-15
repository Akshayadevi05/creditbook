
package com.creditbook.dto;

import com.creditbook.entity.Role;
import com.creditbook.security.AuthUser;

public record LoginResponse(
        String token,
        String name,
        String email,
        Role role,
        Long branchId,
        String branchName) {

    public static LoginResponse of(String token, AuthUser u) {

        return new LoginResponse(
                token,
                u.getName(),
                u.getEmail(),
                u.getRole(),
                u.getBranchId(),
                u.getBranchName()
        );
    }
}
