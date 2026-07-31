package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter


public class ProcessInstanceSummaryModelDTO {
    private String processDefinitionName;

    private String state;

    private String currentStepName;
}
