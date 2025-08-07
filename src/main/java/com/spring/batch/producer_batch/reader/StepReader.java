package com.spring.batch.producer_batch.reader;

import com.spring.batch.producer_batch.utils.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StepReader {

    public FlatFileItemReader<String> readerCsvFile(String filePath, boolean skip){
        FlatFileItemReader<String> reader = new FlatFileItemReader<>();
        reader.setName("readerCsvFile");
        reader.setResource(new FileSystemResource(filePath));
        reader.setEncoding("UTF-8");
        reader.setLineMapper(CommonUtil.lineMapperRemovingUTF8BOM());
        if (skip){
            reader.setLinesToSkip(1);
        }
        return reader;
    }
}
