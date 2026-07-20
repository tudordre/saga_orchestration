package com.saga.orchestrator.config;

import com.saga.common.kafka.KafkaTopics;
import com.saga.common.json.JsonMappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        ObjectMapper objectMapper = JsonMappers.create();
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), new JsonSerializer<>(objectMapper));
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public NewTopic cmdPaymentProcess() {
        return TopicBuilder.name(KafkaTopics.CMD_PAYMENT_PROCESS).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdPaymentRefund() {
        return TopicBuilder.name(KafkaTopics.CMD_PAYMENT_REFUND).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdInventoryReserve() {
        return TopicBuilder.name(KafkaTopics.CMD_INVENTORY_RESERVE).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdInventoryRelease() {
        return TopicBuilder.name(KafkaTopics.CMD_INVENTORY_RELEASE).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdShippingCreate() {
        return TopicBuilder.name(KafkaTopics.CMD_SHIPPING_CREATE).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdOrderComplete() {
        return TopicBuilder.name(KafkaTopics.CMD_ORDER_COMPLETE).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cmdOrderCancel() {
        return TopicBuilder.name(KafkaTopics.CMD_ORDER_CANCEL).partitions(3).replicas(1).build();
    }
}
