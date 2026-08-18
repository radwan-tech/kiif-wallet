package com.example.kiif_wallet.dto.request;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Getter
@Setter
public class TransferRequestDTO {
    @NotNull(message = "مُعرف المرسل إلزامي")
    private Long senderId;

    @NotNull(message = "مُعرف المستقبل إلزامي")
    private Long receiverId;

    @NotNull(message = "المبلغ إلزامي")
    @Positive(message = "يجب أن يكون مبلغ التحويل أكبر من الصفر")
    private BigDecimal amount;
}
