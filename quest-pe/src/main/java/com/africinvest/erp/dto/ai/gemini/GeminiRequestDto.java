package com.africinvest.erp.dto.ai.gemini;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object (DTO) representing the top-level request structure
 * for the Google Gemini API's 'generateContent' endpoint.
 * <p>
 * This object is the main payload sent to the AI service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiRequestDto {

  /**
   * The list of conversational turns or prompts to send to the model.
   * For single-turn requests, this list will typically contain one element.
   * @see Content
   */
  private List<Content> contents;
}