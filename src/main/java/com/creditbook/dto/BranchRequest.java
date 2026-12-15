package com.creditbook.dto;
import jakarta.validation.constraints.NotBlank;
public record BranchRequest(
        @NotBlank(message = "Branch name is required") String name,
        String address) {
}
