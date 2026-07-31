package com.africinvest.erp.agentic.tool.documentTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IDocumentSearchTool {

    @Tool(description = """
            Search indexed documents by name or keyword.
            Use when the user wants to find, list, or browse documents by title or partial name.
            Returns document metadata: name, description, category, year, upload date, related entities.
            """)
    ExplainableModelResponse<List<DocumentModelDTO>> searchDocumentsByName(
            @ToolParam(description = "Document name or keyword to search for", required = false)
            String name
    );
}
