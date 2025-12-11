package com.pixservice.application.wallet;

import com.pixservice.application.dto.DepositRequest;
import com.pixservice.domain.transaction.Transaction;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.WalletRepository;
import com.pixservice.infrastructure.logging.MetricsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepositUseCaseTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private MetricsService metricsService;

    @InjectMocks
    private DepositUseCase depositUseCase;

    private UUID walletId;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        wallet = new Wallet("user123");
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.valueOf(100.00));
    }

    @Test
    void shouldDepositSuccessfully() {
        // Given
        DepositRequest request = new DepositRequest(BigDecimal.valueOf(50.00));
        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // When
        Wallet result = depositUseCase.execute(walletId, request);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(150.00), result.getBalance());
        verify(walletRepository, times(1)).findByIdWithLock(walletId);
        verify(walletRepository, times(1)).save(any(Wallet.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void shouldThrowExceptionWhenWalletNotFound() {
        // Given
        DepositRequest request = new DepositRequest(BigDecimal.valueOf(50.00));
        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            depositUseCase.execute(walletId, request);
        });
    }
}



