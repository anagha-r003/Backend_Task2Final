package com.rapidrise.task2_jwt_crud_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[@#$%^&+=!]).{8,}$",
            message = "Password must contain 8 chars, upper, lower, special symbol"
    )
    private String password;

    @NotBlank
    private String confirmPassword;
}
