package com.spring.batch.producer_batch.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.item.file.LineMapper;

public class CommonUtil {

    private static final String UTF8_BOM = "\uFEFF";

    public static String removeUTF8BOM(String var){
        if (StringUtils.isNotEmpty(var) && var.startsWith(UTF8_BOM)){
            return var.substring(1);
        }
        return var;
    }

    public static LineMapper<String> lineMapperRemovingUTF8BOM(){
        return (line, lineNumber) -> removeUTF8BOM(line);
    }
}
