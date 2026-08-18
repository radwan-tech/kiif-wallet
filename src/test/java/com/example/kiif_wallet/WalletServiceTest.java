package com.example.kiif_wallet;
import com.example.kiif_wallet.entity.Transaction;
import com.example.kiif_wallet.entity.User;
import com.example.kiif_wallet.repository.TransactionRepository;
import com.example.kiif_wallet.repository.UserRepository;
import com.example.kiif_wallet.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletService walletService;

    private User sender;
    private User receiver;

    @BeforeEach
    void setUp() {
        sender = new User();
        sender.setId(1L);
        sender.setName("علي");
        sender.setBalance(new BigDecimal("1000.00"));

        receiver = new User();
        receiver.setId(2L);
        receiver.setName("محمد");
        receiver.setBalance(new BigDecimal("500.00"));
    }

    @Test
    void testSuccessfulFundTransfer() {
        // ترتيب البيانات الوهمية (Mocking)
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // تنفيذ الاختبار
        BigDecimal transferAmount = new BigDecimal("200.00");
        String referenceCode = walletService.transferFunds(1L, 2L, transferAmount);

        // التحقق من النتائج
        assertNotNull(referenceCode);
        assertTrue(referenceCode.startsWith("TXN-"));
        assertEquals(new BigDecimal("800.00"), sender.getBalance());
        assertEquals(new BigDecimal("700.00"), receiver.getBalance());

        // التأكد من استدعاء دوال الحفظ
        verify(userRepository, times(2)).save(any(User.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransferFailsWhenBalanceIsInsufficient() {
        // ترتيب البيانات لمحاكاة رصيد غير كافٍ
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(2L)).thenReturn(Optional.of(receiver));

        BigDecimal excessiveAmount = new BigDecimal("1500.00");

        // التحقق من رمي الاستثناء المتوقع
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            walletService.transferFunds(1L, 2L, excessiveAmount);
        });

        assertEquals("رصيد المرسل غير كافٍ لإتمام العملية", exception.getMessage());

        // التأكد من عدم حدوث أي عملية حفظ في حال فشل الشروط التجارية
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
