package com.bank.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class InstallmentPaymentDTO {

    @NotNull(message = "Credit ID is required")
    private Long creditId;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotNull(message = "Installment number is required")
    @Positive(message = "Installment number must be positive")
    private Integer installmentNumber;

    @NotNull(message = "Payment amount is required")
    @Positive(message = "Payment amount must be positive")
    private BigDecimal paymentAmount;

    // Getters and Setters
    public Long getCreditId() { return creditId; }
    public void setCreditId(Long creditId) { this.creditId = creditId; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }

    public BigDecimal getPaymentAmount() { return paymentAmount; }
    public void setPaymentAmount(BigDecimal paymentAmount) { this.paymentAmount = paymentAmount; }
}