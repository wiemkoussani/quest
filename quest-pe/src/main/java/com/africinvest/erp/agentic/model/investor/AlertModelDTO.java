package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class AlertModelDTO {
    // Reminder/Alert fields
    private String type;
    private String startDate;
    private String endDate;
    private Integer reminderBefore;
    private String description;

    // Compliance Alert fields
    private String name;
    private String scope;
    private String ruleOfActivation;
    private List<String> assignees;
}
