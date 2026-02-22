package com.trading.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "full name is required")
    private String fullName;

    @NotBlank(message = "email is required")
    @Email(message = "Enter the valid email")
    private String email;

    @Size(min = 8, message = "Password must contain 8 characters")
    @NotBlank(message = "password is required")
    private String password;


}
