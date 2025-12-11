package com.pixservice.application.wallet;

import com.pixservice.application.dto.WithdrawRequest;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.domain.wallet.InsufficientBalanceException;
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
class WithdrawUseCaseTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private MetricsService metricsService;

    @InjectMocks
    private WithdrawUseCase withdrawUseCase;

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
    void shouldWithdrawSuccessfully() {
        // Given
        WithdrawRequest request = new WithdrawRequest(BigDecimal.valueOf(50.00));
        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);

        // When
        Wallet result = withdrawUseCase.execute(walletId, request);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(50.00), result.getBalance());
        verify(walletRepository, times(1)).findByIdWithLock(walletId);
        verify(walletRepository, times(1)).save(any(Wallet.class));
    }

    @Test
    void shouldThrowExceptionWhenInsufficientBalance() {
        // Given
        WithdrawRequest request = new WithdrawRequest(BigDecimal.valueOf(150.00));
        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));

        // When & Then
        assertThrows(InsufficientBalanceException.class, () -> {
            withdrawUseCase.execute(walletId, request);
        });
    }
}



