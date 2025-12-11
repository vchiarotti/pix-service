package com.pixservice.domain.idempotency;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class IdempotencyKey {
    private UUID id;
    private String scope;
    private String keyValue;
    private String responseData;
    private LocalDateTime createdAt;

    public IdempotencyKey() {}

    public IdempotencyKey(String scope, String keyValue) {
        this.scope = scope;
        this.keyValue = keyValue;
    }

    public IdempotencyKey(String scope, String keyValue, String responseData) {
        this(scope, keyValue);
        this.responseData = responseData;
    }
}



