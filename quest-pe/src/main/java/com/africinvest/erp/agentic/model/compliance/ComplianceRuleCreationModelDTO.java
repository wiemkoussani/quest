package com.africinvest.erp.agentic.model.compliance;

import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class ComplianceRuleCreationModelDTO {
    private List<String> availableScopes;
    private List<String> availableFields;
    private List<ComplianceFieldDetailModelDTO> fieldDetails;
    private String resolvedScope;
    private List<ComplianceRuleOperandInputDTO> resolvedOperands;
    private List<String> missingMandatoryFields;
    private ComplianceRuleDto savedRule;
}
