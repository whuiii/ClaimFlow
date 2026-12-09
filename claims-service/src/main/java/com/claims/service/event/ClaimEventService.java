package com.claims.service.event;

import com.claims.service.claim.entity.Claim;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimEventService {

    private final OutboxEventRepository outboxEventRepository;

    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(
            Claim claim,
            ClaimEventType eventType,
            UUID recipientId) {

        UUID eventId = UUID.randomUUID();

        ClaimEvent event = new ClaimEvent(

            eventId,

            eventType,

            claim.getId(),

            claim.getClaimNumber(),

            recipientId,

            claim.getStatus(),

            Instant.now().toString(),

            1
        );

        try {

            OutboxEvent outbox = new OutboxEvent();

            outbox.setId(eventId);

            outbox.setClaimId(claim.getId());

            outbox.setEventType(eventType.name());

            outbox.setPayload(
                objectMapper.writeValueAsString(event)
            );

            outboxEventRepository.save(outbox);

        } catch (Exception exception) {

            throw new IllegalStateException(
                "Unable to create claim event",
                exception
            );
        }
    }
}