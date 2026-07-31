package com.africinvest.erp.dto.ai.openAi.vectorStore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object (DTO) representing a request to perform a file search
 * using the OpenAI `/v1/responses` API with the `file_search` tool.
 *
 * <p>This request is used to execute semantic or metadata-based searches
 * across one or more vector stores, allowing the model to retrieve and
 * reason over relevant document content.</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileSearchRequestDTO {

    /**
     * Identifier of the OpenAI model to use for the request.
     */
    private String model;

    /**
     * List of tools to be used in the request.
     * Typically contains a single {@code Tool} of type "file_search".
     */
    private List<Tool> tools;

    /**
     * The input query or question to be answered.
     */
    private String input;
}
