package com.trading.model;

import com.trading.utils.VerificationType;
import lombok.Data;

@Data
public class TwoFactorAuth {

    private Boolean isEnabled = false;
    private VerificationType sendTo;

}
