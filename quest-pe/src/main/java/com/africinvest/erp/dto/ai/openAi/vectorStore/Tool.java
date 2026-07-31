package com.africinvest.erp.dto.ai.openAi.vectorStore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a tool configuration within an OpenAI `/v1/responses` request.
 *
 * <p>Defines the parameters used to perform retrieval operations
 * over one or more vector stores, including result limits and optional metadata filters.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tool {

    /**
     * Type of the tool to use.
     * For file search operations, this should be {@code "file_search"}.
     */
    private String type;

    /**
     * Identifiers of the vector stores where the search will be performed.
     */
    @JsonProperty("vector_store_ids")
    private List<String> vectorStoreIds;

    /**
     * Maximum number of search results to return per query.
     */
    @JsonProperty("max_num_results")
    @Builder.Default
    private Integer maxNumResults = 10;
    /**
     * Optional metadata filters used to restrict the search scope.
     */
    @Builder.Default
    private Map<String, Object> filters = new HashMap<>();
}
