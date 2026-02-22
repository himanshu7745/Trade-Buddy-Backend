package com.trading.repository;

import com.trading.model.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    public OtpVerification findByUserId(Long userId);
}
