package com.fincore.payment.service;

import com.fincore.payment.config.KafkaConfig;
import com.fincore.payment.event.FraudCheckEvent;
import com.fincore.payment.event.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentInitiated(PaymentEvent event) {
        sendSafely(KafkaConfig.TOPIC_PAYMENT_INITIATED, event.transactionReference(), event);
    }

    public void publishPaymentCompleted(PaymentEvent event) {
        sendSafely(KafkaConfig.TOPIC_PAYMENT_COMPLETED, event.transactionReference(), event);
    }

    public void publishPaymentFailed(PaymentEvent event) {
        sendSafely(KafkaConfig.TOPIC_PAYMENT_FAILED, event.transactionReference(), event);
    }

    public void publishFraudCheckResult(FraudCheckEvent event) {
        sendSafely(KafkaConfig.TOPIC_FRAUD_CHECK_RESULT, event.transactionReference(), event);
    }

    private void sendSafely(String topic, String key, Object payload) {
        try {
            kafkaTemplate.send(topic, key, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish event to topic={} key={}: {}", topic, key, ex.getMessage());
                        } else {
                            log.info("Published Kafka event to topic={} key={}", topic, key);
                        }
                    });
        } catch (Exception ex) {
            log.error("Kafka publish exception for topic={} key={}: {}", topic, key, ex.getMessage());
        }
    }
}