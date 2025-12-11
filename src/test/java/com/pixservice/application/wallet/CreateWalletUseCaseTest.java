package com.pixservice.application.wallet;

import com.pixservice.application.dto.CreateWalletRequest;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateWalletUseCaseTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private CreateWalletUseCase createWalletUseCase;

    @Test
    void shouldCreateWalletSuccessfully() {
        // Given
        CreateWalletRequest request = new CreateWalletRequest("user123");
        Wallet savedWallet = new Wallet("user123");
        savedWallet.setId(UUID.randomUUID());
        savedWallet.setBalance(BigDecimal.ZERO);

        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);

        // When
        Wallet result = createWalletUseCase.execute(request);

        // Then
        assertNotNull(result);
        assertEquals("user123", result.getUserId());
        assertEquals(BigDecimal.ZERO, result.getBalance());
        verify(walletRepository, times(1)).save(any(Wallet.class));
    }
}



