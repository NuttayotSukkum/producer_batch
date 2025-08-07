package com.spring.batch.producer_batch.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class BatchProcessingModel {
    private Set<String> flag = new HashSet<>();
    private List<String> filePath = new ArrayList<>();
    private List<KafkaMsg> kafkaMsgList = new ArrayList<>();
}
