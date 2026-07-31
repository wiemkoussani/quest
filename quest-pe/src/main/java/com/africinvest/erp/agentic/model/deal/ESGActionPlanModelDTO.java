package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ESGActionPlanModelDTO {

    private String category;
    private String standardPerformance;
    private String priority;
    private String correctiveAction;
    private String responsibleCategory;
    private String status;
    private Long plannedStartDate;
    private Long plannedEndDate;
}
