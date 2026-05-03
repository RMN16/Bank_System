package com.bank.repository;

import com.bank.model.Credit;
import com.bank.model.Client;
import com.bank.model.PaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CreditRepository extends JpaRepository<Credit, Long> {
    List<Credit> findByClient(Client client);
    List<Credit> findByClientIdAndStatus(Long clientId, Credit.CreditStatus status);
    Optional<Credit> findByIdAndClientId(Long id, Long clientId);
}

@Repository
interface PaymentScheduleRepository extends JpaRepository<PaymentSchedule, Long> {
    List<PaymentSchedule> findByCreditIdOrderByInstallmentNumberAsc(Long creditId);
    Optional<PaymentSchedule> findByCreditIdAndInstallmentNumber(Long creditId, Integer installmentNumber);
    long countByCreditIdAndStatus(Long creditId, PaymentSchedule.PaymentStatus status);
}