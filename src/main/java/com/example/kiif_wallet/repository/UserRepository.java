package com.example.kiif_wallet.repository;

import com.example.kiif_wallet.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // القضاء على مشكلة N+1 بجلب الـ User مع علاقاته في استعلام واحد عبر JOIN
    @EntityGraph(attributePaths = {"sentTransactions"})
    Optional<User> findById(Long id);

    // Projection خفيفة جداً لجلب بيانات الرصيد الأساسية فقط دون تحميل كود الـ Entity كاملاً
    interface UserBalanceView {
        Long getId();
        String getName();
        BigDecimal getBalance();
    }

    Optional<UserBalanceView> findProjectedById(Long id);
}
