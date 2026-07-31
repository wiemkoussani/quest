package com.africinvest.erp.dto.ai.gemini;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a single part of data within a {@link Content} object.
 * <p>
 * In a text-only prompt scenario, this object holds the actual text
 * of the prompt or system instruction.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Part {

  /**
   * The text component of the part, containing the user's query or
   * the system's instructions.
   */
  private String text;
}