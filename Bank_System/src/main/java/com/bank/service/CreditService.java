package com.bank.service;

import com.bank.dto.InstallmentPaymentDTO;
import com.bank.exception.BusinessException;
import com.bank.model.*;
import com.bank.repository.CreditRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class CreditService {

    @Autowired
    private CreditRepository creditRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void markInstallmentAsPaid(InstallmentPaymentDTO request) {
        // Find the credit
        Credit credit = creditRepository.findById(request.getCreditId())
                .orElseThrow(() -> new BusinessException("Credit not found with id: " + request.getCreditId()));

        // Verify credit belongs to client
        if (!credit.getClient().getId().equals(request.getClientId())) {
            throw new BusinessException("Credit does not belong to the specified client");
        }

        // Verify credit is active
        if (credit.getStatus() != Credit.CreditStatus.ACTIVE) {
            throw new BusinessException("Credit is not active. Current status: " + credit.getStatus());
        }

        // Find the payment schedule for this installment
        PaymentSchedule schedule = findPaymentSchedule(credit.getId(), request.getInstallmentNumber());

        // Verify payment is not already paid
        if (schedule.getStatus() == PaymentSchedule.PaymentStatus.PAID) {
            throw new BusinessException("Installment " + request.getInstallmentNumber() + " is already paid");
        }

        // Verify payment amount matches expected installment amount
        if (request.getPaymentAmount().compareTo(schedule.getInstallmentAmount()) != 0) {
            throw new BusinessException(
                    String.format("Payment amount %.2f does not match expected installment amount %.2f",
                            request.getPaymentAmount(), schedule.getInstallmentAmount())
            );
        }

        // Get the associated account
        Account account = credit.getAccount();

        // Verify account exists and is active
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new BusinessException("Associated account is not active");
        }

        // Verify sufficient funds
        if (account.getBalance().compareTo(request.getPaymentAmount()) < 0) {
            throw new BusinessException("Insufficient funds in account. Available: " + account.getBalance());
        }

        // Process payment: debit from account
        account.setBalance(account.getBalance().subtract(request.getPaymentAmount()));

        // Update payment schedule
        schedule.setStatus(PaymentSchedule.PaymentStatus.PAID);
        schedule.setPaidAt(LocalDateTime.now());

        // Update credit remaining amount and paid installments count
        BigDecimal newRemainingAmount = credit.getRemainingAmount().subtract(schedule.getPrincipalPortion());
        credit.setRemainingAmount(newRemainingAmount);
        credit.setPaidInstallments(credit.getPaidInstallments() + 1);

        // Check if credit is fully paid
        if (newRemainingAmount.compareTo(BigDecimal.ZERO) <= 0 ||
                credit.getPaidInstallments() >= credit.getTermMonths()) {
            credit.setStatus(Credit.CreditStatus.PAID_OFF);
        }

        // Save all changes
        entityManager.merge(account);
        entityManager.merge(schedule);
        entityManager.merge(credit);

        // Flush to ensure all updates are persisted
        entityManager.flush();
    }

    private PaymentSchedule findPaymentSchedule(Long creditId, Integer installmentNumber) {
        try {
            return entityManager.createQuery(
                            "SELECT ps FROM PaymentSchedule ps WHERE ps.credit.id = :creditId AND ps.installmentNumber = :installmentNumber",
                            PaymentSchedule.class)
                    .setParameter("creditId", creditId)
                    .setParameter("installmentNumber", installmentNumber)
                    .getSingleResult();
        } catch (Exception e) {
            throw new BusinessException("Payment schedule not found for credit " + creditId +
                    ", installment " + installmentNumber);
        }
    }
}