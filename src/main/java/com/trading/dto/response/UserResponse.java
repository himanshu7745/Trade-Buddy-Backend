package com.trading.dto.response;

import com.trading.model.TwoFactorAuth;
import com.trading.utils.USER_ROLE;
import lombok.Data;

@Data
public class UserResponse {
    private String fullName;
    private String email;
    private TwoFactorAuth twoFactorAuth;
    private USER_ROLE role;
    private String message;

}
