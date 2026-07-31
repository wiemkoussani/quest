package com.africinvest.erp.dto.ai.openAi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContentPartDto {

  private final String type;

  // Used when type is "input_file" - maps to "file_id" in JSON
  @JsonProperty("file_id")
  private final String fileId;

  // Used when type is "input_text" - maps to "text" in JSON
  private final String text;

  // Private Constructor: Only used by the static factory methods
  private ContentPartDto(String type, String fileId, String text) {
    // Simple sanity check: ensures only one data field is set
    if (fileId != null && text != null) {
      throw new IllegalArgumentException("A content part must contain either a file_id or text, but not both.");
    }

    this.type = Objects.requireNonNull(type, "Type cannot be null.");
    this.fileId = fileId;
    this.text = text;
  }

  // -----------------------------------------------------------------
  // Static Factory Methods (The simple, non-complex approach)
  // -----------------------------------------------------------------

  /**
   * Factory method for creating the content part that references an uploaded file.
   * Maps to: {"type": "input_file", "file_id": "..."}
   */
  public static ContentPartDto createFileForFile(String fileId) {
    Objects.requireNonNull(fileId, "File ID cannot be null when creating a file part.");
    return new ContentPartDto("input_file", fileId, null);
  }
  public static ContentPartDto createImageForFile(String fileId) {
    Objects.requireNonNull(fileId, "File ID cannot be null when creating a file part.");
    return new ContentPartDto("input_image", fileId, null);
  }

  /**
   * Factory method for creating the content part that holds the text prompt.
   * Maps to: {"type": "input_text", "text": "..."}
   */
  public static ContentPartDto createTextForFile(String text) {
    Objects.requireNonNull(text, "Text cannot be null when creating a text part.");
    return new ContentPartDto("input_text", null, text);
  }
  public static ContentPartDto createTextForText(String text) {
    Objects.requireNonNull(text, "Text cannot be null when creating a text part.");
    return new ContentPartDto("text", null, text);
  }

}