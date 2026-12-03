package com.gdufe.metacoin.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "token_transaction")
public class TokenTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tx_hash", nullable = false, unique = true, length = 66)
    private String txHash;

    @Column(name = "from_address", nullable = false, length = 42)
    private String fromAddress;

    @Column(name = "to_address", nullable = false, length = 42)
    private String toAddress;

    @Column(name = "amount", nullable = false, precision = 36, scale = 18)
    private BigDecimal amount;

    @Column(name = "gas_used", nullable = false)
    private Long gasUsed;

    @Column(name = "gas_price_gwei", nullable = false, precision = 20, scale = 9)
    private BigDecimal gasPriceGwei;

    @Column(name = "block_number", nullable = false)
    private Long blockNumber;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "tx_type", nullable = false, length = 20)
    private String txType;

    @Column(name = "remark", length = 255)
    private String remark;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "CONFIRMED";
        }
        if (this.txType == null || this.txType.isBlank()) {
            this.txType = "TRANSFER";
        }
        if (this.gasUsed == null) {
            this.gasUsed = 0L;
        }
        if (this.gasPriceGwei == null) {
            this.gasPriceGwei = BigDecimal.ZERO;
        }
        if (this.blockNumber == null) {
            this.blockNumber = 0L;
        }
    }
}
