package com.africinvest.erp.dto.ai.openAi.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Data Transfer Object representing a file stored in OpenAI's system.
 * <p>
 * This object reflects the metadata returned by OpenAI when a file is uploaded,
 * including identifiers, timestamps, size, and its intended purpose.
 */
@Data
public class FileDTO {

    /**
     * Unique identifier for the file within OpenAI's system.
     * This ID is used to reference the file in API operations.
     */
    private String id;

    /**
     * The object type. For OpenAI files, this value is always {@code "file"}.
     */
    private String object;

    /**
     * The size of the file in bytes.
     */
    private long bytes;

    /**
     * Unix timestamp (in seconds) indicating when the file was created.
     */
    @JsonProperty(value = "created_at")
    private long createdAt;

    /**
     * Unix timestamp (in seconds) indicating when the file will expire.
     * <p>
     * This field may be {@code null} if the file does not have an expiration time.
     */
    @JsonProperty(value = "expires_at")
    private long expiresAt;

    /**
     * The original name of the uploaded file.
     */
    private String filename;

    /**
     * The intended purpose of the file, as defined by OpenAI.
     * <p>
     * Supported values include:
     * <ul>
     *     <li>assistants</li>
     *     <li>assistants_output</li>
     *     <li>batch</li>
     *     <li>batch_output</li>
     *     <li>fine-tune</li>
     *     <li>fine-tune-results</li>
     *     <li>vision</li>
     *     <li>user_data</li>
     * </ul>
     */
    private String purpose;
}
