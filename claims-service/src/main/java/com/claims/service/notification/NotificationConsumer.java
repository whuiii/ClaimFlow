package com.claims.service.notification;

import com.claims.service.config.KafkaConfig;
import com.claims.service.event.ClaimEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;

    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = KafkaConfig.CLAIM_EVENTS_TOPIC,
        groupId = "claimflow-notifications"
    )
    @Transactional
    public void consume(String payload) throws Exception {

        ClaimEvent event = objectMapper.readValue(
            payload,
            ClaimEvent.class
        );

        if (event.schemaVersion() != 1) {

            throw new IllegalArgumentException(
                "Unsupported claim event schema version"
            );
        }

        String title = switch (event.eventType()) {

            case CLAIM_SUBMITTED ->
                "Claim submitted";

            case CLAIM_ASSIGNED ->
                "Claim under review";

            case INFORMATION_REQUESTED ->
                "Additional information required";

            case INFORMATION_PROVIDED ->
                "Claimant information received";

            case CLAIM_APPROVED ->
                "Claim approved";

            case CLAIM_REJECTED ->
                "Claim rejected";

            case CLAIM_SETTLED ->
                "Claim settled";
        };

        String message = switch (event.eventType()) {

            case CLAIM_SUBMITTED ->
                "Your claim " + event.claimNumber()
                + " has been successfully submitted.";

            case CLAIM_ASSIGNED ->
                "Your claim " + event.claimNumber()
                + " is now under review.";

            case INFORMATION_REQUESTED ->
                "Additional information is required for claim "
                + event.claimNumber() + ".";

            case INFORMATION_PROVIDED ->
                "The claimant has provided additional information for "
                + event.claimNumber() + ".";

            case CLAIM_APPROVED ->
                "Your claim " + event.claimNumber()
                + " has been approved.";

            case CLAIM_REJECTED ->
                "Your claim " + event.claimNumber()
                + " has been rejected. View the claim for details.";

            case CLAIM_SETTLED ->
                "Settlement has been recorded for claim "
                + event.claimNumber() + ".";
        };

        int insertedRows =
            notificationRepository.insertIfAbsent(

                UUID.randomUUID(),

                event.eventId(),

                event.recipientId(),

                event.claimId(),

                title,

                message,

                Instant.parse(event.occurredAt())
            );

        if (insertedRows == 1) {

            log.info(
                "Notification created for event {}",
                event.eventId()
            );

        } else {

            log.info(
                "Duplicate event ignored: {}",
                event.eventId()
            );
        }
    }
}