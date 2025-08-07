package com.spring.batch.producer_batch.processor;

import com.spring.batch.producer_batch.models.KafkaMsg;
import com.spring.batch.producer_batch.services.BatchHelperService;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Validator;

@Component
@Slf4j
public class StepProcessor implements ItemProcessor<String, KafkaMsg> {

    @Autowired
    private BatchHelperService batchHelperService;

    @Autowired
    private Validator validator;

    @Override
    public KafkaMsg process(@Nonnull String item) throws Exception {
        KafkaMsg.KafkaMsgBuilder kafkaMsg = KafkaMsg.builder();
        try {

            String[] record = item.split("\\|");
            kafkaMsg
                    .title(record[1])
                    .firstName(record[2])
                    .lastName(record[3])
                    .gender(record[4])
                    .address(record[5])
                    .mobileNumber(record[6])
                    .email(record[7])
                    .phoneNumber(record[8])
                    .reason(record[9])
                    .createdDate(record[10])
                    .updatedDate(record[11]);

//            log.info("Kafka mapper: {}",kafkaMsg);
            return kafkaMsg.build();
        }catch (Exception e){
            log.error("Error at processor: {}", e.getMessage());
            return null;
        }
    }
}
