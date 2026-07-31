package com.africinvest.erp.dto.ai.openAi.vectorStore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;
/**
 * Data Transfer Object representing a Vector Store.
 * <p>
 * A vector store is a collection of processed files used by the file search tool.
 * It contains metadata, file processing status, and usage statistics.
 * </p>
 */
@Data
public class VectorStoreDTO {

    /** Unique identifier of the vector store. */
    private String id;

    /** Human-readable name of the vector store. */
    private String name;

    /** Current status of the vector store: {@code expired}, {@code in_progress}, or {@code completed}. */
    private String status;

    /** Object type, always {@code vector_store}. */
    private String object;

    /** Unix timestamp (in seconds) for when the vector store was created. */
    @JsonProperty("created_at")
    private Long createdAt;

    /** Unix timestamp (in seconds) for when the vector store will expire. */
    @JsonProperty("expires_at")
    private Long expiresAt;

    /** Unix timestamp (in seconds) for when the vector store was last active. */
    @JsonProperty("last_active_at")
    private Long lastActiveAt;

    /** Details about the file processing counts within the vector store. */
    @JsonProperty("file_counts")
    private FileCountsDTO fileCounts;

    /** Total number of bytes used by the files in the vector store. */
    @JsonProperty("usage_bytes")
    private Long usageBytes;

    /** Additional structured metadata associated with the vector store (up to 16 key-value pairs). */
    private Map<String, Object> metadata;
}
