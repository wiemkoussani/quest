package com.africinvest.erp.agentic.model.compliance;

import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Data

public class ComplianceAlertCreationModelDTO {
    // fields with possible values — shown to user when missing
    private List<String> availableScopes;
    private List<String> availableSeverities;
    private List<String> availableMonitoringTypes;
    private List<String> availableRules;
    private List<String> availableAlertRoles;
    private List<String> availableNotificationChannels;
    private List<String> availableFrequencyUnits;

    // resolved values after similarity matching
    private String resolvedScope;
    private String resolvedSeverity;
    private String resolvedMonitoringType;
    private List<String> resolvedTargets;
    private String resolvedRule;
    private List<String> resolvedAlertRoles;
    private List<String> resolvedAssignees;
    private List<String> resolvedNotificationChannels;

    // missing mandatory fields — model uses this to ask user
    private List<String> missingMandatoryFields;

    // missing optional fields with suggestions
    private List<String> missingOptionalFields;

    private ComplianceAlertDto savedAlert;

}
