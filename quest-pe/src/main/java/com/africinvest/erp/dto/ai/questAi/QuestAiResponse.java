package com.africinvest.erp.dto.ai.questAi;


import java.io.Serializable;
import java.util.Map;

/**
 * Represents the AI response returned from the AI service.
 * <p>
 * Contains the generated content, model info, usage metrics, processing time, and optional metadata.
 */
public record QuestAiResponse(
        /** The generated text content from the AI */
        String content,

        /** The AI model used (e.g., gpt-4o-mini) */
        String model,

        /** Unique ID for this AI response */
        String id,

        /** Usage metrics (tokens) for this request/response */
        Usage usage,

        /** Processing time in milliseconds (from request start to response) */
        Long processingTimeMs,

        /** Additional metadata returned by the AI service */
        Map<String, Object> metadata
) implements Serializable {}