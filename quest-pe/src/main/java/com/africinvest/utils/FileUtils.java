package com.africinvest.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import org.apache.commons.lang3.RandomStringUtils;

public class FileUtils {

  public static final int ALPHANUMERIC_LENGTH = 16;

  public static String generateStagingUniqueFileName() {
    return "staging_" + generateUniqueFileName();
  }

  public static String generateUniqueFileName() {
    String filename = "";
    long millis = System.currentTimeMillis();
    String datetime = new Date().toString();
    datetime = datetime.replace(" ", "");
    datetime = datetime.replace(":", "");
    String rndchars = RandomStringUtils.randomAlphanumeric(ALPHANUMERIC_LENGTH);
    filename = rndchars + "_" + datetime + "_" + millis;
    return filename;
  }

  public static <T> T readJsonFile(String filePath, Class<T> valueType) throws IOException {
    final ObjectMapper objectMapper = new ObjectMapper();
    byte[] jsonData = Files.readAllBytes(Path.of(filePath));
    return objectMapper.readValue(jsonData, valueType);
  }
}
