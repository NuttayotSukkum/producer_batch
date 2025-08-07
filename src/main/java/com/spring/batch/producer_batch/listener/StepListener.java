package com.spring.batch.producer_batch.listener;

import com.spring.batch.producer_batch.config.KafkaMsgConfig;
import com.spring.batch.producer_batch.models.KafkaMsg;
import com.spring.batch.producer_batch.services.BatchHelperService;
import com.spring.batch.producer_batch.utils.KafkaProducerHelper;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class StepListener implements StepExecutionListener {

    @Value("${kafka.topic.name}")
    private String topic;

    @Autowired
    private BatchHelperService batchHelperService;

    @Autowired
    private KafkaProducerHelper kafkaTemplate;


    @Override
    public void beforeStep(@Nonnull StepExecution stepExecution){
        log.info("================ Before Step ===================== ");
        batchHelperService.getBatchProcessingModel().getKafkaMsgList().clear();
    }

    @Override
    public ExitStatus afterStep(@Nonnull StepExecution stepExecution){
        List<KafkaMsg> kafkaMsgList = batchHelperService.getBatchProcessingModel().getKafkaMsgList();
        try {
            for (KafkaMsg kafkaMsg: kafkaMsgList){
                log.info("============ Strat messaging:{}=============",kafkaMsg);
                kafkaTemplate.sendMessage(topic,kafkaMsg);
            }
        }catch (Exception e){
            log.error("Error during sending kafka message:",e);
            return ExitStatus.FAILED;
        }
        return ExitStatus.COMPLETED;
    }

}
