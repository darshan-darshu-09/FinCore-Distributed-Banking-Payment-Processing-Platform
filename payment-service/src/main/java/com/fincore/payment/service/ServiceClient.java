package com.fincore.payment.service;

import com.fincore.payment.dto.AccountDetailsDto;
import com.fincore.payment.dto.FraudEvaluationDto;
import com.fincore.payment.exception.PaymentException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class ServiceClient {

    private final RestTemplate restTemplate;

    public ServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AccountDetailsDto getAccount(String accountNumber) {
        try {
            AccountDetailsDto account = restTemplate.getForObject(
                    "http://account-service/api/accounts/" + accountNumber,
                    AccountDetailsDto.class
            );
            if (account == null) {
                throw new PaymentException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND);
            }
            return account;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new PaymentException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND);
        } catch (HttpClientErrorException ex) {
            throw new PaymentException("Account service error: " + ex.getResponseBodyAsString(), HttpStatus.BAD_REQUEST);
        }
    }

    public FraudEvaluationDto evaluateFraud(String paymentReference,
                                            Long senderUserId,
                                            String senderAccountNumber,
                                            String receiverAccountNumber,
                                            BigDecimal amount) {
        Map<String, Object> body = new HashMap<>();
        body.put("paymentReference", paymentReference);
        body.put("senderUserId", senderUserId);
        body.put("senderAccountNumber", senderAccountNumber);
        body.put("receiverAccountNumber", receiverAccountNumber);
        body.put("amount", amount);

        FraudEvaluationDto response = restTemplate.postForObject(
                "http://fraud-service/api/fraud/evaluate",
                body,
                FraudEvaluationDto.class
        );
        if (response == null) {
            throw new PaymentException("Fraud service returned empty decision", HttpStatus.SERVICE_UNAVAILABLE);
        }
        return response;
    }

    public void executeAccountTransfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        Map<String, Object> body = Map.of(
                "fromAccountNumber", fromAccountNumber,
                "toAccountNumber", toAccountNumber,
                "amount", amount
        );
        try {
            restTemplate.postForEntity(
                    "http://account-service/api/accounts/internal/transfer",
                    body,
                    Object.class
            );
        } catch (HttpClientErrorException ex) {
            throw new PaymentException("Transfer failed: " + extractErrorMessage(ex), HttpStatus.BAD_REQUEST);
        }
    }

    public void recordLedgerEntries(String transactionReference,
                                    String debitAccountNumber,
                                    String creditAccountNumber,
                                    BigDecimal amount,
                                    String currency,
                                    String description) {
        Map<String, Object> body = new HashMap<>();
        body.put("transactionReference", transactionReference);
        body.put("debitAccountNumber", debitAccountNumber);
        body.put("creditAccountNumber", creditAccountNumber);
        body.put("amount", amount);
        body.put("currency", currency);
        body.put("description", description != null ? description : "Fund transfer");

        restTemplate.postForEntity(
                "http://ledger-service/api/ledger/entries",
                body,
                Object.class
        );
    }

    private String extractErrorMessage(HttpClientErrorException ex) {
        String responseBody = ex.getResponseBodyAsString();
        if (responseBody.contains("\"message\"")) {
            int start = responseBody.indexOf("\"message\":\"");
            if (start != -1) {
                int valueStart = start + 11;
                int valueEnd = responseBody.indexOf("\"", valueStart);
                if (valueEnd != -1) {
                    return responseBody.substring(valueStart, valueEnd);
                }
            }
        }
        return ex.getStatusText();
    }
}