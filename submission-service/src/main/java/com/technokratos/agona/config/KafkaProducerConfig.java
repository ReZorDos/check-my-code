package com.technokratos.agona.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.technokratos.agona.events.model.ResubmittedEvent;
import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import com.technokratos.agona.events.model.SubmissionCreatedEvent;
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

    @Value("${spring.kafka.topic.submission-events}")
    private String submissionEventsTopic;

    @Value("${spring.kafka.topic.review-events}")
    private String reviewersAllocationTopic;

    @Value("${spring.kafka.topic.submission-resubmitted}")
    private String submissionResubmittedTopic;


    @Bean
    public Map<String, Object> baseConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return config;
    }

    @Bean
    public ProducerFactory<String, SubmissionCreatedEvent> submissionProducerFactory() {
        return new DefaultKafkaProducerFactory<>(baseConfig());
    }

    @Bean
    public ProducerFactory<String, ReviewersAllocatedEvent> reviewersEventProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<ReviewersAllocatedEvent> serializer = new JsonSerializer<>(objectMapper);
        serializer.setAddTypeInfo(true);

        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
    }

    @Bean
    public ProducerFactory<String, ResubmittedEvent> resubmittedEventProducerFactory() {
        return new DefaultKafkaProducerFactory<>(baseConfig());
    }

    @Bean
    public KafkaTemplate<String, SubmissionCreatedEvent> submissionKafkaTemplate() {
        return new KafkaTemplate<>(submissionProducerFactory());
    }

    @Bean
    public KafkaTemplate<String, ReviewersAllocatedEvent> reviewersAllocatedEventKafkaTemplate() {
        return new KafkaTemplate<>(reviewersEventProducerFactory());
    }

    @Bean
    public KafkaTemplate<String, ResubmittedEvent> resubmittedEventKafkaTemplate() {
        return new KafkaTemplate<>(resubmittedEventProducerFactory());
    }

    @Bean
    public NewTopic reviewersAllocationEventTopic() {
        return new NewTopic(reviewersAllocationTopic, 3, (short) 1);
    }

    @Bean
    public NewTopic submissionResubmittedTopic() {
        return new NewTopic(submissionResubmittedTopic, 3, (short) 1);
    }

    @Bean
    public NewTopic submissionEventsTopic() {
        return new NewTopic(submissionEventsTopic, 3, (short) 1);
    }

    // DLT topics for consumed topics
    @Bean
    public NewTopic taskExpiredEventsDlt(@Value("${spring.kafka.topic.task-expired-events}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

    @Bean
    public NewTopic reviewCompletedEventsDlt(@Value("${spring.kafka.topic.review-completed-events}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

    @Bean
    public NewTopic taskCreatedEventsDlt(@Value("${spring.kafka.topic.task-created-events}") String topic) {
        return new NewTopic(topic + ".DLT", 3, (short) 1);
    }

}