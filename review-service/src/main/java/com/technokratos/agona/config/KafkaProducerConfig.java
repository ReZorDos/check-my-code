package com.technokratos.agona.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.technokratos.agona.events.model.ReviewCompletedEvent;
import com.technokratos.agona.events.model.ReviewNotAvailableEvent;
import com.technokratos.agona.events.model.ReviewersCreatedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.topic.reviewers-created-events}")
    private String reviewAllocationEventTopic;

    @Value("${spring.kafka.topic.review-completed-events}")
    private String reviewCompletedTopic;

    @Value("${spring.kafka.topic.review-not-available-events}")
    private String reviewNotAvailableTopic;


    @Bean
    public Map<String, Object> baseConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return config;
    }

    @Bean
    public ProducerFactory<String, ReviewersCreatedEvent> submissionProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<ReviewersCreatedEvent> serializer = new JsonSerializer<>(objectMapper);
        serializer.setAddTypeInfo(true);

        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
    }

    @Bean
    public KafkaTemplate<String, ReviewersCreatedEvent> submissionKafkaTemplate() {
        return new KafkaTemplate<>(submissionProducerFactory());
    }

    @Bean
    public ProducerFactory<String, ReviewCompletedEvent> reviewCompletedProducerFactory() {
        return new DefaultKafkaProducerFactory<>(baseConfig());
    }

    @Bean
    public KafkaTemplate<String, ReviewCompletedEvent> reviewCompletedKafkaTemplate() {
        return new KafkaTemplate<>(reviewCompletedProducerFactory());
    }

    @Bean
    public NewTopic reviewersAllocationEventsTopic() {
        return new NewTopic(reviewAllocationEventTopic, 3, (short) 1);
    }

    @Bean
    public NewTopic reviewCompletedTopic() {
        return new NewTopic(reviewCompletedTopic, 3, (short) 1);
    }

    @Bean
    public ProducerFactory<String, ReviewNotAvailableEvent> reviewNotAvailableProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<ReviewNotAvailableEvent> serializer = new JsonSerializer<>(objectMapper);
        serializer.setAddTypeInfo(false);

        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
    }

    @Bean
    public KafkaTemplate<String, ReviewNotAvailableEvent> reviewNotAvailableKafkaTemplate() {
        return new KafkaTemplate<>(reviewNotAvailableProducerFactory());
    }

    @Bean
    public NewTopic reviewNotAvailableEventsTopic() {
        return new NewTopic(reviewNotAvailableTopic, 3, (short) 1);
    }

    // DLT topics for consumed topics
    @Bean
    public NewTopic reviewEventsDlt(@Value("${spring.kafka.topic.review-events}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

    @Bean
    public NewTopic taskCreatedEventsDlt(@Value("${spring.kafka.topic.task-created-events}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

    @Bean
    public NewTopic submissionResubmittedDlt(@Value("${spring.kafka.topic.submission-resubmitted}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

}
