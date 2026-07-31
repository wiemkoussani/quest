package com.africinvest.erp.dto.ai.questAi;

import java.io.Serializable;

/**
 * Represents configurable options for the AI model.
 * <p>
 * Includes model selection, sampling parameters, and token limits.
 */
public record ModelOptions(

        /** Controls creativity of the model output: 0 = precise, 1 = creative */
        Double temperature,

        /** Maximum tokens allowed in the response */
        Integer maxTokens,

        /** Nucleus sampling probability mass to consider (alternative to temperature) */
        Double topP,

        /** Limit sampling to top K tokens */
        Integer topK
) implements Serializable {}