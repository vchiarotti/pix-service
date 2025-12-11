package com.pixservice.application.dto;

import com.pixservice.domain.pix.PixWebhookEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WebhookRequest {
    @NotBlank(message = "endToEndId é obrigatório")
    private String endToEndId;

    @NotBlank(message = "eventId é obrigatório")
    private String eventId;

    @NotNull(message = "eventType é obrigatório")
    private PixWebhookEventType eventType;

    @NotNull(message = "occurredAt é obrigatório")
    private LocalDateTime occurredAt;
}



