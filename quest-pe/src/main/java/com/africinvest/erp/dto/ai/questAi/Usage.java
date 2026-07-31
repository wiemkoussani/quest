package com.africinvest.erp.dto.ai.questAi;

import java.io.Serializable;

/**
 * Represents the token usage for an AI response.
 * <p>
 * Tracks the number of tokens consumed for the prompt, completion, and total.
 */
public record Usage(
        /** Number of tokens used in the prompt */
        Integer promptTokens,

        /** Number of tokens used in the completion */
        Integer completionTokens,

        /** Total tokens used (prompt + completion) */
        Integer totalTokens
) implements Serializable {}