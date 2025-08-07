package com.spring.batch.producer_batch.utils.constants;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class BatchConstant {
    public static final ZoneId BANGKOK_ZONE_ID = ZoneId.of("Asia/Bangkok");
    public static final DateTimeFormatter DEFAULT_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    public static final DateTimeFormatter DATE_WITH_DASH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(BANGKOK_ZONE_ID);
    public static final String BATCH_STATUS = "\n==========================\n" + "Batch status: {}" + "\n==========================";
    public static final String BATCH_STATUS_FAILED = "\n==========================\nBatch status: FAILED\n==========================";
    public static final String STATUS_COMPLETE = "Complete";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_FAILED = "FAILED";
    public static final String CREDIT_LIFE = "CREDITLIFE";
    public static final String REG_EXP_DATE_TIME_FORMAT = "^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2}):(\\d{2}.\\d{3})[+-](\\d{2}):(\\d{2})$";
    public static final String REG_EXP_CHECK_DIGIT = "^\\d{1,18}(\\.\\d{1,2})?$";

}
