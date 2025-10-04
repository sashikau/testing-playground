package com.sashika.testing.playground.repository;

import com.sashika.testing.playground.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
