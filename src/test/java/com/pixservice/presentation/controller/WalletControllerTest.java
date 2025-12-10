package com.pixservice.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pixservice.application.dto.CreateWalletRequest;
import com.pixservice.application.dto.DepositRequest;
import com.pixservice.application.wallet.*;
import com.pixservice.domain.idempotency.repository.IdempotencyKeyRepository;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.presentation.filter.IdempotencyFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = WalletController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = IdempotencyFilter.class))
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateWalletUseCase createWalletUseCase;

    @MockBean
    private RegisterPixKeyUseCase registerPixKeyUseCase;

    @MockBean
    private GetBalanceUseCase getBalanceUseCase;

    @MockBean
    private DepositUseCase depositUseCase;

    @MockBean
    private WithdrawUseCase withdrawUseCase;

    @MockBean
    private IdempotencyKeyRepository idempotencyKeyRepository;

    @Test
    void shouldCreateWallet() throws Exception {
        // Given
        CreateWalletRequest request = new CreateWalletRequest("user123");
        Wallet wallet = new Wallet("user123");
        wallet.setId(UUID.randomUUID());

        when(createWalletUseCase.execute(any())).thenReturn(wallet);

        // When & Then
        mockMvc.perform(post("/wallets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("user123"));
    }

    @Test
    void shouldDeposit() throws Exception {
        // Given
        UUID walletId = UUID.randomUUID();
        DepositRequest request = new DepositRequest(BigDecimal.valueOf(100.00));
        Wallet wallet = new Wallet("user123");
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(200.00));

        when(depositUseCase.execute(any(), any())).thenReturn(wallet);

        // When & Then
        mockMvc.perform(post("/wallets/{id}/deposit", walletId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(200.00));
    }
}

