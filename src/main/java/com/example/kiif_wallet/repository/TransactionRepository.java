package com.example.kiif_wallet.repository;

import com.example.kiif_wallet.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository  extends JpaRepository<Transaction, Long> {
    // جلب سجل المعاملات الخاصة بمستخدم معين (مرسل أو مستقبل) باستخدام استعلام مخصص محسّن
    @Query("SELECT t FROM Transaction t WHERE t.sender.id = :userId OR t.receiver.id = :userId ORDER BY t.timestamp DESC")
    List<Transaction> findAllUserTransactions(@Param("userId") Long userId);
}
