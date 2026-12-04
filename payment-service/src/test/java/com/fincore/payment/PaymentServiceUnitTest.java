package com.fincore.payment;

import com.fincore.payment.dto.AccountDetailsDto;
import com.fincore.payment.dto.FraudEvaluationDto;
import com.fincore.payment.dto.PaymentResponse;
import com.fincore.payment.dto.PaymentTransferRequest;
import com.fincore.payment.entity.Payment;
import com.fincore.payment.entity.PaymentStatus;
import com.fincore.payment.repository.PaymentRepository;
import com.fincore.payment.service.PaymentEventPublisher;
import com.fincore.payment.service.PaymentService;
import com.fincore.payment.service.ServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceUnitTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ServiceClient serviceClient;

    @Mock
    private PaymentEventPublisher eventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    private AccountDetailsDto senderAccount;
    private AccountDetailsDto receiverAccount;

    @BeforeEach
    void setUp() {
        senderAccount = new AccountDetailsDto(
                1L, "FIN1000000001", 2L, "SAVINGS", new BigDecimal("50000.00"), "INR", "ACTIVE"
        );
        receiverAccount = new AccountDetailsDto(
                2L, "FIN1000000002", 3L, "SAVINGS", new BigDecimal("20000.00"), "INR", "ACTIVE"
        );
    }

    @Test
    void processTransfer_successfulMoneyTransfer_returnsCompleted() {
        PaymentTransferRequest request = new PaymentTransferRequest(
                "FIN1000000001", "FIN1000000002", new BigDecimal("5000.00"), "Rent payment", "IDEM-SUCCESS-001"
        );

        when(paymentRepository.findByIdempotencyKey("IDEM-SUCCESS-001")).thenReturn(Optional.empty());
        when(serviceClient.getAccount("FIN1000000001")).thenReturn(senderAccount);
        when(serviceClient.getAccount("FIN1000000002")).thenReturn(receiverAccount);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(serviceClient.evaluateFraud(anyString(), eq(2L), eq("FIN1000000001"), eq("FIN1000000002"), eq(new BigDecimal("5000.00"))))
                .thenReturn(new FraudEvaluationDto(
                        1L, "TXN-TEST", 2L, "FIN1000000001", "FIN1000000002",
                        new BigDecimal("5000.00"), "APPROVED", 10, "Passed all fraud rules"
                ));

        PaymentResponse response = paymentService.processTransfer(2L, null, request);

        assertThat(response.status()).isEqualTo(PaymentStatus.COMPLETED.name());
        assertThat(response.duplicateRequest()).isFalse();
        assertThat(response.amount()).isEqualByComparingTo("5000.00");
        verify(serviceClient).executeAccountTransfer("FIN1000000001", "FIN1000000002", new BigDecimal("5000.00"));
        verify(serviceClient).recordLedgerEntries(anyString(), eq("FIN1000000001"), eq("FIN1000000002"),
                eq(new BigDecimal("5000.00")), eq("INR"), eq("Rent payment"));
        verify(eventPublisher).publishPaymentCompleted(any());
    }

    @Test
    void processTransfer_insufficientBalance_returnsFailed() {
        PaymentTransferRequest request = new PaymentTransferRequest(
                "FIN1000000001", "FIN1000000002", new BigDecimal("90000.00"), "Large transfer", "IDEM-INSUFF-001"
        );

        when(paymentRepository.findByIdempotencyKey("IDEM-INSUFF-001")).thenReturn(Optional.empty());
        when(serviceClient.getAccount("FIN1000000001")).thenReturn(senderAccount);
        when(serviceClient.getAccount("FIN1000000002")).thenReturn(receiverAccount);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentResponse response = paymentService.processTransfer(2L, null, request);

        assertThat(response.status()).isEqualTo(PaymentStatus.FAILED.name());
        assertThat(response.failureReason()).contains("Insufficient balance");
        verify(serviceClient, never()).executeAccountTransfer(anyString(), anyString(), any());
        verify(eventPublisher).publishPaymentFailed(any());
    }

    @Test
    void processTransfer_duplicateIdempotencyKey_returnsExistingPayment() {
        Payment existing = new Payment();
        existing.setId(99L);
        existing.setTransactionReference("TXN-EXISTING01");
        existing.setIdempotencyKey("IDEM-DUP-001");
        existing.setSenderUserId(2L);
        existing.setReceiverUserId(3L);
        existing.setSenderAccountNumber("FIN1000000001");
        existing.setReceiverAccountNumber("FIN1000000002");
        existing.setAmount(new BigDecimal("1500.00"));
        existing.setCurrency("INR");
        existing.setStatus(PaymentStatus.COMPLETED);

        when(paymentRepository.findByIdempotencyKey("IDEM-DUP-001")).thenReturn(Optional.of(existing));

        PaymentTransferRequest request = new PaymentTransferRequest(
                "FIN1000000001", "FIN1000000002", new BigDecimal("1500.00"), "Duplicate test", "IDEM-DUP-001"
        );

        PaymentResponse response = paymentService.processTransfer(2L, "IDEM-DUP-001", request);

        assertThat(response.duplicateRequest()).isTrue();
        assertThat(response.transactionReference()).isEqualTo("TXN-EXISTING01");
        verify(serviceClient, never()).getAccount(anyString());
        verify(serviceClient, never()).executeAccountTransfer(anyString(), anyString(), any());
    }
}