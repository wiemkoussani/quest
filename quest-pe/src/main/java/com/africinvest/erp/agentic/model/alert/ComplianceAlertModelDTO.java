package com.africinvest.erp.agentic.model.alert;

import com.africinvest.erp.enumerations.AlertSeverityEnum;
import com.africinvest.erp.enumerations.FrequencyUnitEnum;
import com.africinvest.erp.enumerations.ComplianceAlertAction;
import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ComplianceAlertModelDTO {

    private String name;
    private String description;
    private boolean active;

    private MonitoringTargetingTypeEnum monitoringTargetingType;
//    private Set<AfricinvestEntityModelDTO> monitoringTargets;

    private AlertSeverityEnum alertSeverity;
    //refactor
//    private ComplianceRuleDto rule;


//    private Set<AfricinvestEntityModelDTO> assignees;
    //refactor
//    private Set<ComplianceEntityFieldDto> alertRoles;

    private Set<ComplianceAlertAction> notificationChannels;
    private String notificationStartTime;
    private String notificationEndTime;
    private Float checkFrequency;
    private FrequencyUnitEnum checkFrequencyUnit;

}
