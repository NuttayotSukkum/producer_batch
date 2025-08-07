package com.spring.batch.producer_batch.listener;

import com.spring.batch.producer_batch.config.BatchProperties;
import com.spring.batch.producer_batch.services.BatchHelperService;
import com.spring.batch.producer_batch.utils.DirectoryUtil;
import com.spring.batch.producer_batch.utils.constants.BatchConstant;
import jakarta.annotation.Nonnull;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JobListener implements JobExecutionListener {

    @Autowired
    private BatchHelperService batchHelperService;

    @Autowired
    private BatchProperties batchProperties;

    @Override
    public void beforeJob(@Nonnull JobExecution jobExecution){

    }

    @Override
    @SneakyThrows
    public void afterJob(@Nonnull JobExecution jobExecution){
        DirectoryUtil.emptyInputDirectory();
        if (!batchHelperService.getBatchProcessingModel().getFlag().isEmpty()){
            log.error("=============== Batch failed =================");
            jobExecution.setStatus(BatchStatus.FAILED);
        }

        if (BatchStatus.COMPLETED.equals(jobExecution.getStatus())){
            log.info(BatchConstant.BATCH_STATUS,jobExecution.getStatus());
            System.exit(0);
        }else {
            log.error(BatchConstant.BATCH_STATUS,jobExecution.getStatus());
            System.exit(1);
        }
    }

}
