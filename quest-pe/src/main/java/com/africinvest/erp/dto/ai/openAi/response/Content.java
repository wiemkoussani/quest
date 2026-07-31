package com.africinvest.erp.dto.ai.openAi.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents the textual or annotated content of an output item.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public  class Content {
    /** Type of content (e.g., "output_text"). */
    private String type;

    /** Actual text output from the model. */
    private String text;

    /** Optional annotations such as citations or references. */
    private List<Object> annotations;
}