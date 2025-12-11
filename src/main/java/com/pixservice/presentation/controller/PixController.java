package com.pixservice.presentation.controller;

import com.pixservice.application.dto.PixTransferRequest;
import com.pixservice.application.dto.PixTransferResponse;
import com.pixservice.application.dto.WebhookRequest;
import com.pixservice.application.pix.ProcessWebhookUseCase;
import com.pixservice.application.pix.TransferPixUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pix")
@RequiredArgsConstructor
@Slf4j
public class PixController {

    private final TransferPixUseCase transferPixUseCase;
    private final ProcessWebhookUseCase processWebhookUseCase;

    @PostMapping("/transfers")
    public ResponseEntity<PixTransferResponse> transfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PixTransferRequest request) {
        PixTransferResponse response = transferPixUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@Valid @RequestBody WebhookRequest request) {
        processWebhookUseCase.execute(request);
        return ResponseEntity.ok().build();
    }
}



