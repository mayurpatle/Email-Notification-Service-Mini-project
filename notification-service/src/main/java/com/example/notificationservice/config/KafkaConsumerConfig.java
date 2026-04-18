package com.example.notificationservice.config;

// -----------------------------------------------------------------------------
// This file is the WIRING DIAGRAM for the Kafka consumer.
// It tells Spring how to turn raw Kafka bytes into our UserRegisteredEvent
// objects, and sets up a "listener container factory" that powers the
// @KafkaListener annotation.
// -----------------------------------------------------------------------------

import com.example.notificationservice.event.UserRegisteredEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    /**
     * Builds the low-level consumer properties.
     * Logic flow: Spring Kafka uses these when creating each consumer instance.
     * We wrap the JsonDeserializer with ErrorHandlingDeserializer so a single
     * malformed message doesn't kill the whole consumer thread — it logs and
     * moves on.
     */
    @Bean
    public Map<String, Object> consumerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        // Wrap JSON deserializer so poison-pill messages don't crash us.
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES,
                "com.example.notificationservice.event,com.example.userservice.event");
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.example.notificationservice.event.UserRegisteredEvent");
        props.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return props;
    }

    /**
     * Factory that builds consumer instances on demand.
     * Logic flow: referenced by the listener-container factory below.
     */
    @Bean
    public ConsumerFactory<String, UserRegisteredEvent> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(consumerConfigs());
    }

    /**
     * The container factory that powers every @KafkaListener method.
     * Logic flow: Spring scans for @KafkaListener, asks this factory to build
     * a listener container backed by the consumer factory. `setConcurrency(3)`
     * spawns 3 consumer threads -> 3 partitions can be processed in parallel.
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserRegisteredEvent>
    kafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, UserRegisteredEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setConcurrency(3);
        return factory;
    }
}
