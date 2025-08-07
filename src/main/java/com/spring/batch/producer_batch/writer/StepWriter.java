package com.spring.batch.producer_batch.writer;

import com.spring.batch.producer_batch.models.KafkaMsg;
import com.spring.batch.producer_batch.services.BatchHelperService;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StepWriter implements ItemWriter<KafkaMsg> {

    @Autowired
    private BatchHelperService batchHelperService;

    @Override
    public void write(@Nonnull Chunk<? extends KafkaMsg> chunk) throws Exception {
        try {
            for (KafkaMsg kafkaMsg: chunk){
                log.info("kafka:{}",kafkaMsg);
                batchHelperService.getBatchProcessingModel().getKafkaMsgList().add(kafkaMsg);
            }
        }catch (Exception e){
            log.error("Error at writer: " , e);
            batchHelperService.getBatchProcessingModel().getKafkaMsgList().clear();
        }
    }
}
