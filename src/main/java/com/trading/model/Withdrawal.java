package com.trading.model;

import com.trading.utils.WithdrawalStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Withdrawal {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private WithdrawalStatus status;

    private Long amount;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    private LocalDateTime date =  LocalDateTime.now();
}
