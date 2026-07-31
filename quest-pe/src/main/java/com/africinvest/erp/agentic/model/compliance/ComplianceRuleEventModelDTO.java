package com.africinvest.erp.agentic.model.compliance;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;
@Getter@Setter


public class ComplianceRuleEventModelDTO {

    private String label;
    private String createdBy;
    private String scope;
    private Set<String> relatedFields;
}
