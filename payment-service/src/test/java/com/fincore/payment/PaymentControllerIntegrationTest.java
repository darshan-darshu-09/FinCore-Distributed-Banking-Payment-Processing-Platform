package com.fincore.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fincore.payment.dto.AccountDetailsDto;
import com.fincore.payment.dto.FraudEvaluationDto;
import com.fincore.payment.dto.PaymentTransferRequest;
import com.fincore.payment.repository.PaymentRepository;
import com.fincore.payment.service.PaymentEventPublisher;
import com.fincore.payment.service.ServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PaymentRepository paymentRepository;

    @MockBean
    private ServiceClient serviceClient;

    @MockBean
    private PaymentEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        when(serviceClient.getAccount("FIN1000000001")).thenReturn(
                new AccountDetailsDto(1L, "FIN1000000001", 2L, "SAVINGS", new BigDecimal("50000.00"), "INR", "ACTIVE")
        );
        when(serviceClient.getAccount("FIN1000000002")).thenReturn(
                new AccountDetailsDto(2L, "FIN1000000002", 3L, "SAVINGS", new BigDecimal("20000.00"), "INR", "ACTIVE")
        );
        when(serviceClient.evaluateFraud(anyString(), eq(2L), eq("FIN1000000001"), eq("FIN1000000002"), any()))
                .thenReturn(new FraudEvaluationDto(
                        1L, "TXN-INT", 2L, "FIN1000000001", "FIN1000000002",
                        new BigDecimal("5000.00"), "APPROVED", 10, "Passed"
                ));
    }

    @Test
    void endToEndTransferAndDuplicateProtectionApiTest() throws Exception {
        PaymentTransferRequest request = new PaymentTransferRequest(
                "FIN1000000001", "FIN1000000002", new BigDecimal("5000.00"), "API Transfer", "IDEM-API-001"
        );

        // First request succeeds and creates payment
        mockMvc.perform(post("/api/payments/transfer")
                        .header("X-User-Id", "2")
                        .header("Idempotency-Key", "IDEM-API-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.duplicateRequest", is(false)))
                .andExpect(jsonPath("$.amount", is(5000.0)));

        // Duplicate request with same idempotency key returns 200 OK with duplicateRequest=true
        mockMvc.perform(post("/api/payments/transfer")
                        .header("X-User-Id", "2")
                        .header("Idempotency-Key", "IDEM-API-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.duplicateRequest", is(true)));

        // Stats endpoint reflects single transaction
        mockMvc.perform(get("/api/payments/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTransactions", is(1)))
                .andExpect(jsonPath("$.completedTransactions", is(1)));
    }

    @Test
    void insufficientBalanceTransferApiTest() throws Exception {
        PaymentTransferRequest request = new PaymentTransferRequest(
                "FIN1000000001", "FIN1000000002", new BigDecimal("75000.00"), "Over balance", "IDEM-API-002"
        );

        mockMvc.perform(post("/api/payments/transfer")
                        .header("X-User-Id", "2")
                        .header("Idempotency-Key", "IDEM-API-002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("FAILED")));
    }
}