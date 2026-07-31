package com.africinvest.erp.dto.ai.openAi;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ResponseMessageDto {
  /**
   * The role of the author of this message.
   * Common roles include:
   * <ul>
   * <li>{@code "system"}: for initial instructions that set the model's behavior.</li>
   * <li>{@code "user"}: for the user's prompt, which may include text and media parts.</li>
   * <li>{@code "assistant"}: for the model's response history.</li>
   * </ul>
   */
  private String role;

  /**
   * The content of the message itself.
   * <p>
   * In the multi-modal format, this field is a list where each element (a {@code ContentPartDto})
   * represents a different piece of data, such as a block of text or a reference to an image/file.
   * </p>
   */
  @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
  private String content;


  }