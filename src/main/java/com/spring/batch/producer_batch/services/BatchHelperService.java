package com.spring.batch.producer_batch.services;

import com.spring.batch.producer_batch.models.BatchProcessingModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Service
public class BatchHelperService {

    private final BatchProcessingModel batchProcessingModel;

    public BatchHelperService(){
        this.batchProcessingModel = new BatchProcessingModel();
    }

}
