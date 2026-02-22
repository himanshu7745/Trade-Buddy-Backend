package com.trading.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "This field is required")
    @Email(message = "Enter the valid email")
    String email;


    @Size(min = 8, message = "Password must contain 8 characters")
    @NotBlank(message = "password is required")
    private String password;
}
