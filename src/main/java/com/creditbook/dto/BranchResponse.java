package com.creditbook.dto;
import com.creditbook.entity.Branch;
public record BranchResponse(Long id, String name, String address) {
    public static BranchResponse from(Branch b) {
        return new BranchResponse(b.getId(), b.getName(), b.getAddress());
    }
}