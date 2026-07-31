package com.africinvest.erp.agentic.rag.model;

import java.util.List;

public record RagAnswerDTO(String answer, List<String> sourceDocumentNames) {
}
