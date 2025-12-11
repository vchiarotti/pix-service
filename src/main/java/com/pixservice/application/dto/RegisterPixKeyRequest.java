package com.pixservice.application.dto;

import com.pixservice.domain.wallet.PixKeyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterPixKeyRequest {
    @NotBlank(message = "keyValue é obrigatório")
    private String keyValue;

    @NotNull(message = "keyType é obrigatório")
    private PixKeyType keyType;
}



