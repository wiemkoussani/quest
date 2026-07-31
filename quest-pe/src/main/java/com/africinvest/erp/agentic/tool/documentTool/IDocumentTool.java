package com.africinvest.erp.agentic.tool.documentTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentContentResponseDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IDocumentTool {

    @Tool(description = """
            Search document content to answer a question using indexed document files.
            Use when the user asks what a document says, wants information extracted from documents,
            or asks a question that requires reading document content.
            Returns the answer and the names of the source documents used.
            Optionally scope the search to specific document names.
            """)
    ExplainableModelResponse<DocumentContentResponseDTO> searchDocumentContent(
            @ToolParam(description = "The user's question about document content")
            String question,
            @ToolParam(description = "Optional list of document names to scope the search", required = false)
            List<String> documentNames
    );
}
