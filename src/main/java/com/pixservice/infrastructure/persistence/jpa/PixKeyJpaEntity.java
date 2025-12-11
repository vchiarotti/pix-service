package com.pixservice.infrastructure.persistence.jpa;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pix_keys", uniqueConstraints = {
    @UniqueConstraint(columnNames = "key_value")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PixKeyJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(name = "key_value", nullable = false, unique = true)
    private String keyValue;

    @Column(name = "key_type", nullable = false, length = 50)
    private String keyType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}



