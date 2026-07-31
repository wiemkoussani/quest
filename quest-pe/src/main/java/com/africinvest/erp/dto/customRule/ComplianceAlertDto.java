package com.africinvest.erp.dto.customRule;

import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AlertSeverityEnum;
import com.africinvest.erp.enumerations.FrequencyUnitEnum;
import com.africinvest.erp.enumerations.ComplianceAlertAction;
import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
public class ComplianceAlertDto {

  private Long id;
  private String name;
  private String description;
  private boolean active;

  private MonitoringTargetingTypeEnum monitoringTargetingType;
  private Set<AfricinvestEntityDto> monitoringTargets = new HashSet<>();

  private AlertSeverityEnum alertSeverity;
  private ComplianceRuleDto rule;


  private Set<AlertAssigneeDto> assignees = new HashSet<>();
  private Set<ComplianceEntityFieldDto> alertRoles = new HashSet<>();

  private Set<ComplianceAlertAction> notificationChannels = new HashSet<>();
  private Long notificationStartTime;
  private Long notificationEndTime;
  private Float checkFrequency;
  private FrequencyUnitEnum checkFrequencyUnit;
  private Float reminderFrequency;
  private FrequencyUnitEnum reminderFrequencyUnit;

}
