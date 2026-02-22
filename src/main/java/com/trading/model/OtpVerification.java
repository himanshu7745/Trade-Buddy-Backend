package com.trading.model;

import com.trading.utils.VerificationType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class OtpVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String otp;
    @OneToOne
    private User user;

    private String email;
    private String mobile;
    private VerificationType verificationType;
}
