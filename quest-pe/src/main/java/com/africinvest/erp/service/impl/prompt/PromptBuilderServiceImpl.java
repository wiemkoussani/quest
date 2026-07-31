package com.africinvest.erp.service.impl.prompt;

import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.exception.custom.JsonConversionException;
import com.africinvest.erp.exception.custom.JsonExtractionException;
import com.africinvest.erp.exception.custom.JsonParsingException;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class PromptBuilderServiceImpl implements IPromptBuilderService {
  private final ObjectMapper objectMapper;

    public PromptBuilderServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
      this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    }


    @Override
  public String addLanguageToSystemPrompt(String systemPrompt, Language language) {
      return systemPrompt +
              (language == Language.FR
                      ? OpenAiPrompt.generateTheAnswerInFrenchPrompt
                      : OpenAiPrompt.generateTheAnswerInEnglishPrompt);
    }

  @Override
  public String extractJsonObject(String response) {
    if (response == null || response.isBlank()) {
      throw new JsonExtractionException("Response is empty or null");
    }

    String trimmed = response.trim();

    int startIdx = trimmed.indexOf('{');
    int endIdx = trimmed.lastIndexOf('}');

    if (startIdx == -1 || endIdx == -1 || startIdx > endIdx) {
      throw new JsonExtractionException("No JSON object found in response");
    }

    return trimmed.substring(startIdx, endIdx + 1).trim();
  }

  @Override
  public Map<String, Object> parseJsonToMap(String response) {

    String jsonString = extractJsonObject(response);
    try {
      // Parse JSON string into Map
      return objectMapper.readValue(jsonString, new TypeReference<Map<String, Object>>() {});
    } catch (JsonProcessingException e) {
      throw new JsonParsingException("Failed to parse JSON response", e);
    }
  }

  @Override
  public <T> T parseJsonToEntity(String json, Class<T> entityClass) {
    if (json == null || json.isBlank()) {
      return null;
    }
    try {
      return objectMapper.readValue(json, entityClass);
    } catch (JsonProcessingException e) {
      throw new JsonParsingException("Failed to parse JSON to " + entityClass.getSimpleName(), e);
    }
  }


  @Override
  public String convertToPrettyJson(Object input) {
    try {
      return objectMapper
              .writerWithDefaultPrettyPrinter()
              .writeValueAsString(input);
    } catch (JsonProcessingException e) {
      throw new JsonConversionException("Failed to convert object to pretty JSON.", e);
    }
  }

  @Override
  public String convertToJson(Object input) {
    try {
      return objectMapper.writeValueAsString(input);
    } catch (Exception e) {
      log.error("[JSON] Failed to convert object to JSON. Type: {}, Value: {}",
              input != null ? input.getClass().getSimpleName() : "null", input, e);
      throw new JsonConversionException("Failed to convert object to JSON.", e);
    }
  }

  @Override
  public <T> String buildPromptWithJsonOutput(String systemPrompt, Class<T> entityClass) {
    StringBuilder promptBuilder = new StringBuilder();
    promptBuilder.append(systemPrompt).append("\n\n");

    // Append JSON output instructions
    promptBuilder.append("### JSON output format (must follow exactly):\n");

    // Dynamically generate JSON template from entity class fields
    Map<String, Object> jsonTemplate = new LinkedHashMap<>();
    Arrays.stream(entityClass.getDeclaredFields())
            .forEach(field -> {
              Class<?> type = field.getType();
              if (List.class.isAssignableFrom(type)) {
                jsonTemplate.put(field.getName(), List.of("<fill " + field.getName() + ">"));
              } else {
                jsonTemplate.put(field.getName(), "<" + field.getName() + ">");
              }
            });

    String jsonString = convertToPrettyJson(jsonTemplate);
    promptBuilder.append(jsonString).append("\n");

    return promptBuilder.toString();
  }

}
