package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

/**
 * Wrapper returned by the outline endpoint.
 *
 * <p>Always HTTP 200. The {@code kind} discriminates between a successfully
 * generated outline and a conversational message back to the user (entity not
 * found, request out of scope, etc.). The frontend shows {@code MESSAGE}
 * responses as an assistant bubble in Phase 1 and stays on the same phase so
 * the user can refine and retry.
 */
public record OutlineResponse(
        Kind kind,
        OutlineDto outline,
        String message,
        List<String> suggestions
) implements Serializable {

    public enum Kind { OUTLINE, MESSAGE }

    public static OutlineResponse outline(OutlineDto outline) {
        return new OutlineResponse(Kind.OUTLINE, outline, null, List.of());
    }

    public static OutlineResponse message(String message, List<String> suggestions) {
        return new OutlineResponse(Kind.MESSAGE, null, message,
                suggestions == null ? List.of() : suggestions);
    }
}
