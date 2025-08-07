package com.spring.batch.producer_batch.config;

import com.spring.batch.producer_batch.listener.JobListener;
import com.spring.batch.producer_batch.listener.StepListener;
import com.spring.batch.producer_batch.models.KafkaMsg;
import com.spring.batch.producer_batch.processor.StepProcessor;
import com.spring.batch.producer_batch.reader.StepReader;
import com.spring.batch.producer_batch.services.BatchHelperService;
import com.spring.batch.producer_batch.utils.DirectoryUtil;
import com.spring.batch.producer_batch.writer.StepWriter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.builder.SimpleJobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.util.CollectionUtils;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.paginators.ListObjectsV2Iterable;

import java.io.File;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

import static com.spring.batch.producer_batch.utils.constants.BatchConstant.BANGKOK_ZONE_ID;

@Slf4j
@Configuration
public class BatchConfig {
    @Autowired
    private BatchProperties batchProperties;

    @Autowired
    private S3Client s3Client;

    @Autowired
    private BatchHelperService batchHelperService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JdbcTransactionManager transactionManager;

    @Autowired
    private StepReader reader;

    @Autowired
    private StepProcessor processor;

    @Autowired
    private StepWriter writer;

    @Autowired
    private StepListener listener;

    @Autowired
    private JobListener jobListener;

    @Value("${kafka.topic.name}")
    private String topic;

    @Bean
    @SneakyThrows
    public Job userDetail(){
        DirectoryUtil.emptyInputDirectory();


        log.info("============= Step 1 ==============");

        List<String> downloadedFiles = new ArrayList<>();
        try{
            ListObjectsV2Request listObjectsV2Request = ListObjectsV2Request.builder()
                    .bucket(batchProperties.getS3Bucket().getS3BucketName())
                    .prefix(batchProperties.getS3Bucket().getS3PrefixPath())
                    .build();

            ListObjectsV2Iterable listObjectsV2Iterable = s3Client.listObjectsV2Paginator(listObjectsV2Request);

            log.info("================= Step 2:{} ================",listObjectsV2Iterable);

            for (ListObjectsV2Response page: listObjectsV2Iterable){
                if (CollectionUtils.isEmpty(page.contents())){
                    log.warn("Path not found {}",batchProperties.getS3Bucket());
                    continue;
                }
               for (S3Object object : page.contents()){
                   String fileName = Paths.get(object.key()).getFileName().toString();
                    log.info("file name:{}",fileName);
                   if (!fileName.endsWith(".csv")){
                       log.warn("File is not csv formatter");
                       continue;
                   }

                   if (!fileName.startsWith("test_") || fileName.length() < 21 ){
                       log.info("File is wrong format");
                        continue;
                   }

                   if (compareDateTime(fileName)){
                        GetObjectRequest downloadCSV = GetObjectRequest.builder()
                                .bucket(batchProperties.getS3Bucket().getS3BucketName())
                                .key(object.key())
                                .build();

                        File csvFile = new File("input/"+fileName);
                        s3Client.getObject(downloadCSV, Paths.get(csvFile.getAbsolutePath()));
                        downloadedFiles.add(csvFile.getAbsolutePath());
                   }
               }
            }
        }catch (AwsServiceException | SdkClientException e){
            log.error("Error while downloading files from S3",e);
        }
        batchHelperService.getBatchProcessingModel().setFilePath(downloadedFiles);
        sortFiles(batchHelperService.getBatchProcessingModel().getFilePath());

        final List<Step> listStep = new ArrayList<>();

        String stepName = "";
        int i = 1;

        for (String filePath:batchHelperService.getBatchProcessingModel().getFilePath()){
//            log.error("================== Batch failed: {}=====================",filePath);

            stepName = "step" + (i++) + "_" +   filePath;
            listStep.add(new StepBuilder(stepName,jobRepository)
                    .<String, KafkaMsg>chunk(batchProperties.getChunkSize(),transactionManager)
                    .reader(reader.readerCsvFile(filePath,true))
                    .processor(processor)
                    .writer(writer)
                    .listener(listener)
                    .build());

        }

        if (listStep.isEmpty()){
            throw new IllegalStateException("Can not create step process file");
        }

        final SimpleJobBuilder jobBuilder = new JobBuilder("Batch_Producer_MSG",jobRepository)
                .listener(jobListener)
                .start(listStep.getFirst());


        for (int j = 1; j < listStep.size(); j++) {
            jobBuilder.next(listStep.get(j));
        }

        return jobBuilder.build();


    }

    private void sortFiles(List<String> files){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyyHHmm");

        files.sort(Comparator.comparing(file -> {
            String fileName = file.replace(".csv","");
            try {
                return LocalDateTime.parse(fileName,formatter);
            }catch (DateTimeException e){
                log.warn("Filename format invalid: {}", fileName);
                return LocalDateTime.MAX;
            }
        }));


        batchHelperService.getBatchProcessingModel().setFilePath(files);
    }

    private String fileFormatter(LocalDateTime dateTime){
        String dateTimeFormatter = dateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        var fileFormatter = "test"+"_"+dateTimeFormatter+".csv";
        log.info("file formatter:{}",fileFormatter);
        return fileFormatter;
    }

    private boolean compareDateTime(String dateTime){

        ZonedDateTime now = ZonedDateTime.now(BANGKOK_ZONE_ID);
        LocalDate today = now.toLocalDate();
        LocalDate yesterday = now.minusDays(1).toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
        String date = dateTime.replace("test_","").replace(".csv","");

        log.info("Date :{}",date);
        LocalDate timeFromFile = LocalDate.parse(date,formatter);

        return timeFromFile.isEqual(today) || timeFromFile.equals(yesterday);

    }
}

