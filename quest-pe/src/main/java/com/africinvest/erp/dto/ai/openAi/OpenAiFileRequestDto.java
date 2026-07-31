package com.africinvest.erp.dto.ai.openAi;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) representing the top-level request structure
 * for the OpenAI API's 'generateContent' or 'Completions' endpoint.
 * <p>
 * This object is the main payload sent to the AI service, containing the
 * model identifier and the conversation history or prompt messages.
 * </p>
 */
@Data
@NoArgsConstructor
public class OpenAiFileRequestDto {

  /**
   * The model ID to use for the request, e.g., "gpt-3.5-turbo" or "gpt-4". This field specifies which AI model should process the request.
   */
  private String model;
  /**
   * A list of messages composing the conversation history or the prompt. In the context of a chat completion, this list typically
   * alternates between "user" and "assistant" roles, optionally starting with a "system" message.
   */
  private List<MessageDto> input;

  /**
   * Constructs a new OpenAiTextRequestDto with the specified model and messages.
   *
   * @param model    The model ID to use for the request.
   * @param messages The list of messages for the prompt/conversation.
   */
  public OpenAiFileRequestDto(String model, List<MessageDto> messages) {
    this.model = model;
    this.input = messages;
  }
}
