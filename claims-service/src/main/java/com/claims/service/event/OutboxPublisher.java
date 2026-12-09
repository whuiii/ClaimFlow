package com.claims.service.event;

import com.claims.service.config.KafkaConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 3000)
    public void publishPendingEvents() {

        List<OutboxEvent> events =
            outboxEventRepository
                .findTop20ByPublishedFalseOrderByCreatedAtAsc();

        for (OutboxEvent event : events) {

            event.setAttempts(
                event.getAttempts() + 1
            );

            try {

                kafkaTemplate.send(

                    KafkaConfig.CLAIM_EVENTS_TOPIC,

                    event.getClaimId().toString(),

                    event.getPayload()

                ).get(12, TimeUnit.SECONDS);

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                return;

            } catch (Exception exception) {

                outboxEventRepository.save(event);

                log.warn(
                    "Unable to publish event {}. Will retry.",
                    event.getId()
                );

                // Stop this batch when Kafka is unavailable.

                return;
            }

            event.setPublished(true);

            event.setPublishedAt(Instant.now());

            outboxEventRepository.save(event);

            log.info(
                "Published claim event: {} - {}",
                event.getEventType(),
                event.getId()
            );
        }
    }
}