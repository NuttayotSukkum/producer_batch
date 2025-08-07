package com.spring.batch.producer_batch.utils;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.spring.batch.producer_batch.models.KafkaMsg;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerHelper {

    private final KafkaTemplate<String, KafkaMsg> kafkaTemplate;

    public KafkaProducerHelper(KafkaTemplate<String, KafkaMsg> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic,KafkaMsg message){
        kafkaTemplate.send(topic,message);
    }
}
