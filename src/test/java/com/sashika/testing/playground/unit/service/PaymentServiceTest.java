package com.sashika.testing.playground.unit.service;

import com.sashika.testing.playground.model.Payment;
import com.sashika.testing.playground.model.PaymentStatus;
import com.sashika.testing.playground.repository.PaymentRepository;
import com.sashika.testing.playground.service.EmailService;
import com.sashika.testing.playground.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PaymentService paymentService;

    /**
     * Demonstrates basic stubbing and interaction verification with Mockito.
     *
     * Features:
     * - Stubbing: Configure the repository mock to return a controlled object when saving.
     * - Execution: Run the real service logic with valid input.
     * - State Assertion: Verify that the returned object has the expected values.
     * - Interaction Verification: Ensure the repository's save method was called exactly once.
     *
     * Purpose: Valid input should result in a payment being saved and returned with correct state,
     * proving that the service interacts correctly with its dependency.
     */
    @Test
    void createPayment_ShouldSavePayment_WhenAmountValid() {
        Payment saved = new Payment();
        saved.setId(1L);
        saved.setCustomerId("C123");
        saved.setAmount(100.0);
        saved.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.save(any(Payment.class))).thenReturn(saved);

        Payment result = paymentService.createPayment("C123", 100.0);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    /**
     * Demonstrates exception testing and negative-path interaction verification.
     *
     * Features:
     * - Exception Assertion: Verify that invalid input triggers an IllegalArgumentException
     *   with the correct error message.
     * - Interaction Verification: Confirm that the repository is never called when validation fails.
     *
     * Purpose: Ensures the service enforces business validation (amount must be > 0) and avoids
     * unnecessary persistence when given invalid input.
     */
    @Test
    void createPayment_ShouldThrow_WhenAmountInvalid() {
        assertThatThrownBy(() ->
                paymentService.createPayment("C123", -5.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amount must be > 0");

        verify(paymentRepository, never()).save(any(Payment.class));
    }


    /**
     * Use doAnswer(): when the side effect of the dependency matters for the service behavior you’re testing.
     *
     * In this example:
     * - Normally, JPA assigns an ID when saving an entity.
     * - Our mock repository doesn't know how to do that.
     * - We use doAnswer() to simulate this DB side effect by setting an ID.
     * - This allows us to verify that the EmailService is called with the correct payment ID.
     *
     * Purpose: Validates that service logic depending on generated IDs works correctly even with mocks,
     * by simulating the DB's side effect.
     */
    @Test
    void shouldSendEmailWithAssignedPaymentId() {

        doAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(99L); // simulate DB assigning an ID
            return p;
        }).when(paymentRepository).save(any(Payment.class));

        Payment result = paymentService.createPayment("C123", 100.0);

        assertThat(result.getId()).isEqualTo(99L);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);

        verify(emailService).sendPaymentConfirmation("C123", 99L);
    }

    @ParameterizedTest(name = "Amount {0} should result in status {1}")
    @CsvSource({
            "100, PENDING",
            "0, ERROR",
            "-5, ERROR"
    })
    void shouldHandleVariousAmounts(double amount, String expectedStatus) {
        if ("ERROR".equals(expectedStatus)) {
            assertThatThrownBy(() -> paymentService.createPayment("C123", amount))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Amount must be > 0");

            verify(paymentRepository, never()).save(any(Payment.class));
        } else {
            Payment saved = new Payment();
            saved.setId(1L);
            saved.setCustomerId("C123");
            saved.setAmount(amount);
            saved.setStatus(PaymentStatus.PENDING);

            when(paymentRepository.save(any(Payment.class))).thenReturn(saved);

            Payment result = paymentService.createPayment("C123", amount);

            assertThat(result.getStatus()).isEqualTo(PaymentStatus.valueOf(expectedStatus));
            verify(paymentRepository).save(any(Payment.class));
        }
    }
}
