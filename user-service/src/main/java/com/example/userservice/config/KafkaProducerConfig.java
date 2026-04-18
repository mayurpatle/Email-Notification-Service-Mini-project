package com.example.userservice.config;

// -----------------------------------------------------------------------------
// This file is the WIRING DIAGRAM for the Kafka producer.
// It builds three beans:
//   1. ProducerFactory  -> knows how to create Kafka producer instances
//   2. KafkaTemplate    -> the easy-to-use "send message" helper we inject everywhere
//   3. NewTopic         -> auto-creates the topic on startup (dev convenience)
// -----------------------------------------------------------------------------

import com.example.userservice.event.UserRegisteredEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    // Injected from application.properties — keeps config out of Java source.
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${app.kafka.topic.user-registered}")
    private String topicName;

    /**
     * Builds the low-level producer settings: broker address + serializers.
     * Logic flow: Spring calls this once at startup, the returned map is
     * handed to the ProducerFactory below.
     */
    @Bean
    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // ACKS=all => wait for leader + replicas to confirm write (durability).
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        // Retry a few times on transient network errors.
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        return props;
    }

    /**
     * Factory that produces Kafka Producer instances on demand.
     * Logic flow: called once; produces one reusable factory that
     * KafkaTemplate will pull producers from.
     */
    @Bean
    public ProducerFactory<String, UserRegisteredEvent> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    /**
     * The KafkaTemplate is the high-level "send a message" helper.
     * Logic flow: services inject this bean and simply call
     * `kafkaTemplate.send(topic, message)` — Spring handles the rest.
     */
    @Bean
    public KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Auto-creates the topic at startup if it doesn't already exist.
     * Logic flow: Spring's KafkaAdmin picks up this NewTopic bean and issues
     * a CREATE_TOPICS request to the broker on boot. Makes local dev painless.
     */
    @Bean
    public NewTopic userRegisteredTopic() {
        return TopicBuilder.name(topicName)
                .partitions(3)      // 3 partitions => up to 3 consumers in parallel
                .replicas(1)        // 1 replica is fine for local dev
                .build();
    }
}
