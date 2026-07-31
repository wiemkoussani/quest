package com.africinvest.erp.domain.complianceAlert;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.enumerations.AlertSeverityEnum;
import com.africinvest.erp.enumerations.FrequencyUnitEnum;
import com.africinvest.erp.enumerations.ComplianceAlertAction;
import com.africinvest.erp.enumerations.MonitoringTargetingTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public class ComplianceAlert implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String name;
  @Column
  private String description;
  @Column
  private boolean active;

  @Enumerated(EnumType.STRING)
  private MonitoringTargetingTypeEnum monitoringTargetingType;
  @ElementCollection
  private Set<Long> monitoringTargets;


  @Enumerated(EnumType.STRING)
  private AlertSeverityEnum alertSeverity;
  @ManyToOne
  private ComplianceRule rule;

  @OneToMany(cascade = CascadeType.ALL)
  private Set<AlertAssignee> assignees;
  @Deprecated
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = org.hibernate.annotations.CascadeType.REMOVE)
  private List<Long> assigneeIds;
  @ElementCollection
  @Enumerated(EnumType.STRING)
  private Set<ComplianceAlertAction> notificationChannels;
  private Long notificationStartTime;
  private Long notificationEndTime;
  private Float checkFrequency;
  @Enumerated(EnumType.STRING)
  private FrequencyUnitEnum checkFrequencyUnit;
  private Float reminderFrequency;
  @Enumerated(EnumType.STRING)
  private FrequencyUnitEnum reminderFrequencyUnit;

  @ManyToMany
  private Set<ComplianceEntityField> alertRoles;


}
