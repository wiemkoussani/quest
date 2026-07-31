package com.africinvest.erp.dto.ai.openAi.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents a single output item in the response, which may contain text or annotations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutputItem {
    /** Type of output item (e.g., "message", "file_search_call"). */
    private String type;

    /** Unique identifier of the output item. */
    private String id;

    /** Completion status of the item (e.g., "completed"). */
    private String status;

    /** Role of the message sender (e.g., "assistant", "system"). */
    private String role;

    /** List of content elements produced by this output item. */
    private List<Content> content;
}