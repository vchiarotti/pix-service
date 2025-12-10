package com.pixservice.domain.pix;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class PixTransfer {
    private UUID id;
    private String endToEndId;
    private UUID fromWalletId;
    private UUID toWalletId;
    private BigDecimal amount;
    private PixTransferStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PixTransfer() {}

    public PixTransfer(String endToEndId, UUID fromWalletId, UUID toWalletId, BigDecimal amount) {
        this.endToEndId = endToEndId;
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.amount = amount;
        this.status = PixTransferStatus.PENDING;
    }

    public void confirm() {
        if (this.status == PixTransferStatus.REJECTED) {
            throw new IllegalStateException("Não é possível confirmar uma transferência rejeitada");
        }
        if (this.status == PixTransferStatus.CONFIRMED) {
            return;
        }
        this.status = PixTransferStatus.CONFIRMED;
    }

    public void reject() {
        if (this.status == PixTransferStatus.CONFIRMED || this.status == PixTransferStatus.SETTLED) {
            throw new IllegalStateException("Não é possível rejeitar uma transferência já confirmada");
        }
        if (this.status == PixTransferStatus.REJECTED) {
            return;
        }
        this.status = PixTransferStatus.REJECTED;
    }

    public boolean isFinalStatus() {
        return this.status == PixTransferStatus.CONFIRMED || 
               this.status == PixTransferStatus.REJECTED ||
               this.status == PixTransferStatus.SETTLED;
    }
}

