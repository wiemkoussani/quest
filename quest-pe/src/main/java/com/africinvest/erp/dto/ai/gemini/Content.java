package com.africinvest.erp.dto.ai.gemini;


import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a single turn of content in the conversational history
 * sent to the Gemini model.
 * <p>
 * A Content object typically holds the text prompts from the user
 * and/or the system instructions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Content {

  /**
   * The list of individual data parts that make up this content turn.
   * For text-only prompts, this will contain one or more {@link Part} objects
   * with the text field populated.
   * @see Part
   */
  private List<Part> parts;
}