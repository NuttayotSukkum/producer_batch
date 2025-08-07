package com.spring.batch.producer_batch.utils;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

@Slf4j
public class DirectoryUtil {
    private static final Path INPUT_PATH = Paths.get("input/");

    public static void emptyInputDirectory(){
        try{
            if (Files.exists(INPUT_PATH)){
                deleteDirectory(INPUT_PATH);
                log.info("Deleted existing /input directory");
                Files.createDirectories(INPUT_PATH);
            }

            log.info("create directory success");

        }catch (IOException io){
            log.error("Error while preparing /input directory", io);
        }
    }

    @SneakyThrows
    public static void deleteDirectory(Path path){
        try (Stream<Path> pathStream = Files.walk(path)){
            pathStream.sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        }catch (IOException io){
                            log.error("Failed to delete: {}", p, io);
                        }
                    });
        }


    }
}
