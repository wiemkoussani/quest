package com.africinvest.erp.agentic.model.document;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentContentResponseDTO {
    private String answer;
    private List<String> sourceDocumentNames;
}
