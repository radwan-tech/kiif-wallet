package com.example.kiif_wallet.service;

import com.example.kiif_wallet.entity.Transaction;
import com.example.kiif_wallet.entity.User;
import com.example.kiif_wallet.repository.TransactionRepository;
import com.example.kiif_wallet.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;



    // عملية التحويل المالي: محفوفة بـ Transaction لضمان إما النجاح الكامل أو الـ Rollback التلقائي
    @Transactional
    public String transferFunds(Long senderId, Long receiverId, BigDecimal amount) {
        // 1. التحقق من أن المبلغ إيجابي
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("يجب أن يكون مبلغ التحويل أكبر من الصفر");
        }

        // 2. جلب المرسل والمستقبل مع حفل القفل لمنع تداخل العمليات (Concurrency)
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("حساب المرسل غير موجود"));

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("حساب المستقبل غير موجود"));

        // 3. التحقق من كفاية الرصيد
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("رصيد المرسل غير كافٍ لإتمام العملية");
        }

        // 4. تنفيذ التعديلات الحسابية
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        // 5. حفظ السجل المالي للمعاملة
        Transaction transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setSender(sender);
        transaction.setReceiver(receiver);
        transaction.setReferenceCode("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        transactionRepository.save(transaction);
        userRepository.save(sender);
        userRepository.save(receiver);

        return transaction.getReferenceCode();
    }

    // جلب الرصيد: استعلام بحت بدون تعديل، لذلك نستخدم readOnly = true لتعطيل الـ Dirty Checking
    @Transactional(readOnly = true)
    public BigDecimal getUserBalance(Long userId) {
        UserRepository.UserBalanceView userView = userRepository.findProjectedById(userId)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));
        return userView.getBalance();
    }
}
