package com.africinvest.erp.dto.ai.questAi;


import java.io.Serializable;

/**
 * Represents a request to the AI service.
 * <p>
 * Encapsulates both prompt content and model configuration options.
 */
public record QuestAiRequest(
        Prompt prompt,
        ModelOptions options,
        AiMode aiMode
) implements Serializable {}