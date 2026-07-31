package com.africinvest.erp.agentic.model.compliance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComplianceFieldDetailModelDTO {
    private String fieldName;
    private List<String> availableOperators;
    private List<String> possibleValues;
    private boolean isNamedEntity;
}
