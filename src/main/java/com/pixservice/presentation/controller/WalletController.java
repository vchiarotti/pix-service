package com.pixservice.presentation.controller;

import com.pixservice.application.dto.*;
import com.pixservice.application.wallet.*;
import com.pixservice.domain.wallet.PixKey;
import com.pixservice.domain.wallet.Wallet;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
@Slf4j
public class WalletController {

    private final CreateWalletUseCase createWalletUseCase;
    private final RegisterPixKeyUseCase registerPixKeyUseCase;
    private final GetBalanceUseCase getBalanceUseCase;
    private final DepositUseCase depositUseCase;
    private final WithdrawUseCase withdrawUseCase;

    @PostMapping
    public ResponseEntity<Wallet> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        Wallet wallet = createWalletUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(wallet);
    }

    @PostMapping("/{id}/pix-keys")
    public ResponseEntity<PixKey> registerPixKey(
            @PathVariable UUID id,
            @Valid @RequestBody RegisterPixKeyRequest request) {
        PixKey pixKey = registerPixKeyUseCase.execute(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pixKey);
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable UUID id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime at) {
        BalanceResponse balance = getBalanceUseCase.execute(id, at);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Wallet> deposit(
            @PathVariable UUID id,
            @Valid @RequestBody DepositRequest request) {
        Wallet wallet = depositUseCase.execute(id, request);
        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Wallet> withdraw(
            @PathVariable UUID id,
            @Valid @RequestBody WithdrawRequest request) {
        Wallet wallet = withdrawUseCase.execute(id, request);
        return ResponseEntity.ok(wallet);
    }
}



