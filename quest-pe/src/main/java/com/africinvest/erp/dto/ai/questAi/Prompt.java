package com.africinvest.erp.dto.ai.questAi;

import java.io.Serializable;

/**
 * Represents the prompt content sent to the AI.
 * <p>
 * Includes system-level instructions and the user query.
 */
public record Prompt(
        /** The system-level instruction or persona for the AI (e.g., "You are a helpful assistant.") */
        String systemPrompt,

        /** The user's actual question or command for the AI */
        String userPrompt
) implements Serializable {}