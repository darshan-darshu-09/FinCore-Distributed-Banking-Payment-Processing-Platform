package com.fincore.fraud.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "fraud.rules")
public class FraudRuleProperties {

    private BigDecimal maxTransactionLimit = new BigDecimal("100000.00");
    private BigDecimal largeTransactionThreshold = new BigDecimal("50000.00");
    private int velocityWindowMinutes = 5;
    private int reviewTransactionsPerWindow = 3;
    private int maxTransactionsPerWindow = 5;

    public BigDecimal getMaxTransactionLimit() {
        return maxTransactionLimit;
    }

    public void setMaxTransactionLimit(BigDecimal maxTransactionLimit) {
        this.maxTransactionLimit = maxTransactionLimit;
    }

    public BigDecimal getLargeTransactionThreshold() {
        return largeTransactionThreshold;
    }

    public void setLargeTransactionThreshold(BigDecimal largeTransactionThreshold) {
        this.largeTransactionThreshold = largeTransactionThreshold;
    }

    public int getVelocityWindowMinutes() {
        return velocityWindowMinutes;
    }

    public void setVelocityWindowMinutes(int velocityWindowMinutes) {
        this.velocityWindowMinutes = velocityWindowMinutes;
    }

    public int getReviewTransactionsPerWindow() {
        return reviewTransactionsPerWindow;
    }

    public void setReviewTransactionsPerWindow(int reviewTransactionsPerWindow) {
        this.reviewTransactionsPerWindow = reviewTransactionsPerWindow;
    }

    public int getMaxTransactionsPerWindow() {
        return maxTransactionsPerWindow;
    }

    public void setMaxTransactionsPerWindow(int maxTransactionsPerWindow) {
        this.maxTransactionsPerWindow = maxTransactionsPerWindow;
    }
}