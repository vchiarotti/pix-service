package com.pixservice.domain.wallet;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Getter
@Setter
public class PixKey {
    private UUID id;
    private UUID walletId;
    private String keyValue;
    private PixKeyType keyType;
    private LocalDateTime createdAt;

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\+[1-9]\\d{1,14}$");

    public PixKey() {}

    public PixKey(UUID walletId, String keyValue, PixKeyType keyType) {
        this.walletId = walletId;
        this.keyValue = keyValue;
        this.keyType = keyType;
        validate();
    }

    private void validate() {
        if (keyValue == null || keyValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Chave Pix não pode ser vazia");
        }

        switch (keyType) {
            case EMAIL:
                if (!EMAIL_PATTERN.matcher(keyValue).matches()) {
                    throw new IllegalArgumentException("Email inválido");
                }
                break;
            case PHONE:
                if (!PHONE_PATTERN.matcher(keyValue).matches()) {
                    throw new IllegalArgumentException("Telefone inválido. Use formato E.164: +5511999999999");
                }
                break;
            case EVP:
                if (keyValue.length() != 36 || !isValidUUID(keyValue)) {
                    throw new IllegalArgumentException("EVP deve ser um UUID válido");
                }
                break;
        }
    }

    private boolean isValidUUID(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}



