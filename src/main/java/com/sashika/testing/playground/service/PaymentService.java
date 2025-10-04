package com.sashika.testing.playground.service;

import com.sashika.testing.playground.model.Payment;
import com.sashika.testing.playground.model.PaymentStatus;
import com.sashika.testing.playground.repository.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository repo;
    private final EmailService emailService;

    public PaymentService(PaymentRepository repo, EmailService emailService) {
        this.repo = repo;
        this.emailService = emailService;
    }

    public Payment createPayment(String customerId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be > 0");
        }
        Payment p = new Payment();
        p.setCustomerId(customerId);
        p.setAmount(amount);
        p.setStatus(PaymentStatus.PENDING);
        Payment saved = repo.save(p);

        emailService.sendPaymentConfirmation(saved.getCustomerId(), saved.getId());

        return saved;
    }

    public Payment markAsSuccess(Long id) {
        Payment p = repo.findById(id).orElseThrow();
        p.setStatus(PaymentStatus.SUCCESS);
        return repo.save(p);
    }
}
