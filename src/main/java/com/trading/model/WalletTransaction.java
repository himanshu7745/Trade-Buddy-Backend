package com.trading.model;

import com.trading.utils.WalletTransactionType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class WalletTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL)
    private Wallet wallet;

    private WalletTransactionType type;

    private LocalDateTime date = LocalDateTime.now();

    private String transferId;

    private String purpose;

    private Long amount;
}
