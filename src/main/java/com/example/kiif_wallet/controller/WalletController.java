package com.example.kiif_wallet.controller;

import com.example.kiif_wallet.dto.request.TransferRequestDTO;
import com.example.kiif_wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // نقطة اتصال التحويل المالي مع تفعيل التحقق الفوري عبر @Valid

    @PostMapping("/transfer")
    public ResponseEntity<String> transferFunds(@Valid @RequestBody TransferRequestDTO requestDTO) {
        String referenceCode = walletService.transferFunds(
                requestDTO.getSenderId(),
                requestDTO.getReceiverId(),
                requestDTO.getAmount()
        );
        return ResponseEntity.ok("تمت عملية التحويل بنجاح. رقم المرجع: " + referenceCode);
    }

    // نقطة اتصال جلب الرصيد
    @GetMapping("/{userId}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long userId) {
        BigDecimal balance = walletService.getUserBalance(userId);
        return ResponseEntity.ok(balance);
    }
}
