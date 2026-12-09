package com.claims.service.config;

import org.apache.kafka.clients.admin.NewTopic;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableScheduling
public class KafkaConfig {

    public static final String CLAIM_EVENTS_TOPIC =
        "claim.events";

    @Bean
    public NewTopic claimEventsTopic() {

        return TopicBuilder
            .name(CLAIM_EVENTS_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {

        return new DefaultErrorHandler(
            new FixedBackOff(
                3000L,
                FixedBackOff.UNLIMITED_ATTEMPTS
            )
        );
    }
}