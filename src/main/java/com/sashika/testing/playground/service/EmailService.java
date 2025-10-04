package com.sashika.testing.playground.service;

public interface EmailService {
    void sendPaymentConfirmation(String customerId, Long paymentId);
}
