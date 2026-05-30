package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.ReviewNotAvailableEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewNotAvailableProducerService {

    private final KafkaTemplate<String, ReviewNotAvailableEvent> reviewNotAvailableKafkaTemplate;

    @Value("${spring.kafka.topic.review-not-available-events}")
    private String topic;

    public void send(ReviewNotAvailableEvent event) {
        reviewNotAvailableKafkaTemplate.send(topic, event);
        log.info("Review not available event sent. Topic: {}, taskId: {}", topic, event.taskId());
    }
}
