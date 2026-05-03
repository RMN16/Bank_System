package com.bank.controller;

import com.bank.dto.InstallmentPaymentDTO;
import com.bank.service.CreditService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credits")
@CrossOrigin(origins = "http://localhost:3000")
public class CreditController {

    @Autowired
    private CreditService creditService;

    @PostMapping("/payments")
    public ResponseEntity<Void> markInstallmentPaid(@Valid @RequestBody InstallmentPaymentDTO request) {
        creditService.markInstallmentAsPaid(request);
        return ResponseEntity.ok().build();
    }
}