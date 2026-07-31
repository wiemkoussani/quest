package com.africinvest.erp.service.prompt;

import com.africinvest.erp.enumerations.Language;

import java.util.Map;

public interface IPromptBuilderService {

  /**
   * Adds a language-specific instruction to the system prompt
   * so the AI generates responses in the given language.
   *
   * @param systemPrompt the base system prompt
   * @param language the desired response language
   * @return the system prompt with a language instruction appended
   */
  String addLanguageToSystemPrompt(String systemPrompt, Language language);

  String extractJsonObject(String response);

  Map<String, Object> parseJsonToMap(String response);

  /**
   * Converts a given object to its JSON string representation.
   *
   * @param input the object to convert to JSON
   * @return a pretty-printed JSON string representation of the input object
   * @throws JsonConversionException if the conversion to JSON fails
   */
  String convertToPrettyJson(Object input);

  String convertToJson(Object input);

  /**
   * Parses a JSON string into an instance of the specified entity class.
   *
   * @param json        the JSON string to parse
   * @param entityClass the class of the entity to parse into
   * @param <T>         the type of the entity
   * @return an instance of the specified entity class populated with data from the JSON string
   * @throws JsonProcessingException if parsing fails or JSON is invalid
   */
  <T> T parseJsonToEntity(String json, Class<T> entityClass);

  /**
   * Builds a user prompt for the AI and appends JSON output instructions
   * that correspond to the structure of the given entity class.
   *
   * The AI is expected to respond in exactly this JSON format,
   * based on the fields of the entityClass.
   *
   * @param userPrompt the base prompt from the user
   * @param entityClass the class whose structure defines the required JSON format
   * @param <T> the type of the entity class
   * @return the full prompt string ready to send to the AI
   */
  <T> String buildPromptWithJsonOutput(String systemPrompt, Class<T> entityClass);
}
