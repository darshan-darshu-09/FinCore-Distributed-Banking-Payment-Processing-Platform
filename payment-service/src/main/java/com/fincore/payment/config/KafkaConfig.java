package com.fincore.payment.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_PAYMENT_INITIATED = "payment-initiated";
    public static final String TOPIC_PAYMENT_COMPLETED = "payment-completed";
    public static final String TOPIC_PAYMENT_FAILED = "payment-failed";
    public static final String TOPIC_FRAUD_CHECK_RESULT = "fraud-check-result";

    @Bean
    public NewTopic paymentInitiatedTopic() {
        return TopicBuilder.name(TOPIC_PAYMENT_INITIATED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentCompletedTopic() {
        return TopicBuilder.name(TOPIC_PAYMENT_COMPLETED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentFailedTopic() {
        return TopicBuilder.name(TOPIC_PAYMENT_FAILED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic fraudCheckResultTopic() {
        return TopicBuilder.name(TOPIC_FRAUD_CHECK_RESULT).partitions(1).replicas(1).build();
    }
}