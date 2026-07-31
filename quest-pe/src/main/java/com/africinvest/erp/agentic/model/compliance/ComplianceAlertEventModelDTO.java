package com.africinvest.erp.agentic.model.compliance;

import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
@Getter
@Setter

public class ComplianceAlertEventModelDTO {

    private String name;
    private MonitoringTargetingTypeEnum monitoringTargetingType;
    private String ruleName;
    private Set<String> assigneeNames;
    private String description;
}
