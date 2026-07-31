package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.alert.ComplianceAlertModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceAlertEventModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AlertMapper.class, ComplianceRuleMapper.class})

public abstract class ComplianceAlertMapper {

  @Autowired
  private IComplianceRuleService complianceRuleService;
  @Autowired
  private ComplianceEntityFieldRepository fieldRepository;


  @Mapping(target = "monitoringTargets", source = "complianceAlert", qualifiedByName = "getMonitoringTargets")
  public abstract ComplianceAlertDto complianceAlertDtoToComplianceAlertDto(
      ComplianceAlert complianceAlert);

  @Mapping(target = "ruleName", source = "rule.label")
  @Mapping(target = "assigneeNames", source = "assignees", qualifiedByName = "mapAssigneeNames")
  @Mapping(target = "monitoringTargetingType", source = "monitoringTargetingType")
  public abstract ComplianceAlertEventModelDTO complianceAlertToComplianceAlertEventModelDTO(ComplianceAlert complianceAlert);

  @Named("mapAssigneeNames")
  protected Set<String> mapAssigneeNames(Set<AlertAssignee> assignees) {
    if (assignees == null) return new HashSet<>();
    return assignees.stream()
            .map(AlertAssignee::getName)
            .collect(Collectors.toSet());
  }

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "monitoringTargets", source = "complianceAlertDto", qualifiedByName = "getMonitoringTargetsIds")
  @Mapping(target = "alertRoles", source = "complianceAlertDto", qualifiedByName = "getAlertRoles")
  public abstract void updateComplianceAlertFromDto(ComplianceAlertDto complianceAlertDto, @MappingTarget ComplianceAlert complianceAlert);


  @Mapping(target = "alertRoles", source = "complianceAlertDto", qualifiedByName = "getAlertRoles")
  @Mapping(target = "monitoringTargets", source = "complianceAlertDto", qualifiedByName = "getMonitoringTargetsIds")
  public abstract ComplianceAlert complianceAlertDtoToComplianceAlert(
      ComplianceAlertDto complianceAlertDto);

  @Named("getMonitoringTargets")
  protected Set<AfricinvestEntityDto> getMonitoringTargets(ComplianceAlert complianceAlert) {
    if (complianceAlert.getRule() == null) {
      return new HashSet<>();
    }
    return complianceRuleService.getEntitiesById(
        complianceAlert.getRule().getScope().getClassPath(),
        complianceAlert.getMonitoringTargets());
  }

  @Named("getAlertRoles")
  protected Set<ComplianceEntityField> getAlertRoles(ComplianceAlertDto complianceAlertDto) {
    if (complianceAlertDto.getAlertRoles() == null) {
      return new HashSet<>();
    }
    List<Long> alertRoleIds = complianceAlertDto.getAlertRoles().stream().map(
        ComplianceEntityFieldDto::getId).collect(
        Collectors.toList());
    return fieldRepository.findAllById(alertRoleIds).stream().collect(Collectors.toSet());
  }

  @Named("getMonitoringTargetsIds")
  protected Set<Long> getMonitoringTargetsIds(ComplianceAlertDto complianceAlertDto) {
    if (complianceAlertDto.getMonitoringTargets() == null) {
      return new HashSet<>();
    }
    return complianceAlertDto.getMonitoringTargets().stream().map(
        AfricinvestEntityDto::getId).collect(Collectors.toSet());
  }

  @Named("copyComplianceAlert")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "assignees", source = "assignees", qualifiedByName = "copyAlertAssignee")
  public abstract ComplianceAlert copyComplianceAlert(ComplianceAlert complianceAlert);

  @Named("toTimestamp")
  String toTimestamp(Long value) {
    if (value == null) return null;
    return Instant.ofEpochSecond(value)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  @Named("toStringTimestamp")
  public String toStringTimestamp(Long value) {
    if (value == null) return null;
    return Instant.ofEpochSecond(value)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  @Mapping(target = "notificationStartTime", source = "notificationStartTime",qualifiedByName = "toStringTimestamp")
  @Mapping(target = "notificationEndTime", source = "notificationEndTime",qualifiedByName = "toStringTimestamp")
  public abstract ComplianceAlertModelDTO complianceAlertToComplianceAlertModelDTO(ComplianceAlert complianceAlert);

}
