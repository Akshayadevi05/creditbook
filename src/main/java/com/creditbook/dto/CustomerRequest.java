package com.creditbook.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record CustomerRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "\\d{10}", message = "Phone must be exactly 10 digits") String phone,
        String address){

}