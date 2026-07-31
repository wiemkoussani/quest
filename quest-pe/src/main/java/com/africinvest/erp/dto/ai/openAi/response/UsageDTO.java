package com.africinvest.erp.dto.ai.openAi.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents token usage statistics for this response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsageDTO {
    /** Number of input tokens sent to the model. */
    @JsonProperty("input_tokens")
    private Integer inputTokens;

    /** Details about input token composition. */
    @JsonProperty("input_tokens_details")
    private InputTokensDetails inputTokensDetails;

    /** Number of tokens generated in the output. */
    @JsonProperty("output_tokens")
    private Integer outputTokens;

    /** Details about output token composition (e.g., reasoning tokens). */
    @JsonProperty("output_tokens_details")
    private OutputTokensDetails outputTokensDetails;

    /** Total number of tokens consumed (input + output). */
    @JsonProperty("total_tokens")
    private Integer totalTokens;


    /**
     * Provides details about cached input tokens (useful for performance tracking).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InputTokensDetails {
        /** Number of tokens fetched from cache instead of reprocessed. */
        @JsonProperty("cached_tokens")
        private Integer cachedTokens;
    }

    /**
     * Provides details about reasoning-related output tokens.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutputTokensDetails {
        /** Number of reasoning tokens used in the output. */
        @JsonProperty("reasoning_tokens")
        private Integer reasoningTokens;
    }
}