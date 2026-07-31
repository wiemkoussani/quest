package com.africinvest.erp.agentic.tool.compliance;

import com.africinvest.erp.agentic.model.compliance.*;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.complianceRule.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Component
@Slf4j
public class ComplianceToolImpl implements ComplianceTool {

    private final IComplianceAlertService complianceAlertService;
    private final IComplianceRuleService complianceRuleService;
    private final IAfricinvestEntityService africinvestEntityService;

    @Override
    public List<ComplianceAlertEventModelDTO> getComplianceAlerts() {
        return complianceAlertService.getComplianceAlertsModel();
    }

    @Override
    public List<ComplianceRuleEventModelDTO> getComplianceRules() {
        return complianceAlertService.getComplianceRuleModel();
    }

    @Override
    public ComplianceAlertCreationModelDTO prepareComplianceAlert(
            String name, String scope, String severity, String description, String active,
            String monitoringType, List<String> targetNames, String ruleName,
            List<String> alertRoleNames, List<String> assigneeNames,
            List<String> notificationChannels, String startTime, String endTime,
            Float checkFrequency, String checkFrequencyUnit, Boolean confirm) {
        return prepareInternal(
                name, scope, severity, description, active,
                monitoringType, targetNames, ruleName,
                alertRoleNames, assigneeNames, notificationChannels,
                startTime, endTime, checkFrequency, checkFrequencyUnit, confirm, null);
    }

    @Override
    public ComplianceAlertCreationModelDTO modifyComplianceAlert(
            String alertName, String name, String scope, String severity, String description,
            String active, String monitoringType, List<String> targetNames, String ruleName,
            List<String> alertRoleNames, List<String> assigneeNames,
            List<String> notificationChannels, String startTime, String endTime,
            Float checkFrequency, String checkFrequencyUnit, Boolean confirm) {

        // --- load existing alert ---
        List<String> availableAlertNames = complianceAlertService.getComplianceAlertsModel()
                .stream().map(ComplianceAlertEventModelDTO::getName).collect(Collectors.toList());
        List<String> matchedAlertName = AgenticUtils.resolveMatchesWithSimilaritySearch(
                List.of(alertName), availableAlertNames , null );
        if (matchedAlertName.isEmpty())
            throw new RuntimeException("Alert not found: " + alertName);

        ComplianceAlertDto existing = complianceAlertService.getComplianceAlertByName(matchedAlertName.get(0));

        // --- merge: use user input if provided, otherwise keep existing value ---
        String mergedName = (name != null && !name.isBlank()) ? name : existing.getName();
        String mergedDescription = (description != null && !description.isBlank()) ? description : existing.getDescription();
        String mergedActive = (active != null && !active.isBlank()) ? active

                : (existing.isActive() ? "yes" : "no");
        String mergedScope = (scope != null && !scope.isBlank()) ? scope
                : (existing.getRule() != null && existing.getRule().getScope() != null
                   ? existing.getRule().getScope().getName()
                   : null);
        String mergedMonitoringType = (monitoringType != null && !monitoringType.isBlank()) ? monitoringType
                : (existing.getMonitoringTargetingType() != null
                   ? existing.getMonitoringTargetingType().name().charAt(0)
                     + existing.getMonitoringTargetingType().name().substring(1).toLowerCase()
                   : null);
        List<String> mergedTargetNames = (targetNames != null && !targetNames.isEmpty()) ? targetNames
                : existing.getMonitoringTargets().stream().map(AfricinvestEntityDto::getName).collect(Collectors.toList());
        String mergedRuleName = (ruleName != null && !ruleName.isBlank()) ? ruleName
                : (existing.getRule() != null ? existing.getRule().getLabel() : null);
        List<String> mergedAlertRoleNames = (alertRoleNames != null && !alertRoleNames.isEmpty()) ? alertRoleNames
                : existing.getAlertRoles().stream().map(ComplianceEntityFieldDto::getFieldName).collect(Collectors.toList());
        List<String> mergedAssigneeNames = (assigneeNames != null && !assigneeNames.isEmpty()) ? assigneeNames
                : existing.getAssignees().stream().map(AlertAssigneeDto::getName).collect(Collectors.toList());
        List<String> mergedChannels = (notificationChannels != null && !notificationChannels.isEmpty()) ? notificationChannels
                : existing.getNotificationChannels().stream()
                  .map(c -> c.name().charAt(0) + c.name().substring(1).toLowerCase())
                  .collect(Collectors.toList());
        String mergedSeverity = (severity != null && !severity.isBlank()) ? severity
                : (existing.getAlertSeverity() != null
                   ? existing.getAlertSeverity().name().charAt(0) + existing.getAlertSeverity().name().substring(1).toLowerCase()
                   : null);
        String mergedStartTime = (startTime != null && !startTime.isBlank()) ? startTime
                : (existing.getNotificationStartTime() != null
                   ? LocalTime.ofInstant(java.time.Instant.ofEpochMilli(existing.getNotificationStartTime()), ZoneId.systemDefault())
                     .format(DateTimeFormatter.ofPattern("HH:mm"))
                   : null);
        String mergedEndTime = (endTime != null && !endTime.isBlank()) ? endTime
                : (existing.getNotificationEndTime() != null
                   ? LocalTime.ofInstant(java.time.Instant.ofEpochMilli(existing.getNotificationEndTime()), ZoneId.systemDefault())
                     .format(DateTimeFormatter.ofPattern("HH:mm"))
                   : null);
        Float mergedFrequency = (checkFrequency != null) ? checkFrequency : existing.getCheckFrequency();
        String mergedFrequencyUnit = (checkFrequencyUnit != null && !checkFrequencyUnit.isBlank()) ? checkFrequencyUnit
                : (existing.getCheckFrequencyUnit() != null
                   ? existing.getCheckFrequencyUnit().name().charAt(0) + existing.getCheckFrequencyUnit().name().substring(1).toLowerCase()
                   : null);

        confirm = true ;
        return prepareInternal(
                mergedName, mergedScope, mergedSeverity, mergedDescription, mergedActive,
                mergedMonitoringType, mergedTargetNames, mergedRuleName,
                mergedAlertRoleNames, mergedAssigneeNames, mergedChannels,
                mergedStartTime, mergedEndTime, mergedFrequency, mergedFrequencyUnit,
                confirm, existing.getId());
    }

    private ComplianceAlertCreationModelDTO prepareInternal(
            String name, String scope, String severity, String description, String active,
            String monitoringType, List<String> targetNames, String ruleName,
            List<String> alertRoleNames, List<String> assigneeNames,
            List<String> notificationChannels, String startTime, String endTime,
            Float checkFrequency, String checkFrequencyUnit, Boolean confirm, Long existingId) {

        ComplianceAlertCreationModelDTO result = new ComplianceAlertCreationModelDTO();

        // --- load all candidates ---
        List<ComplianceEntityDto> allEntities = complianceRuleService.getComplianceEntityDtos();
        List<String> availableScopes = allEntities.stream().map(ComplianceEntityDto::getName).collect(Collectors.toList());

        List<String> availableSeverities = Arrays.stream(AlertSeverityEnum.values())
                .map(e -> e.name().charAt(0) + e.name().substring(1).toLowerCase())
                .collect(Collectors.toList());

        List<String> availableMonitoringTypes = Arrays.stream(MonitoringTargetingTypeEnum.values())
                .map(e -> e.name().charAt(0) + e.name().substring(1).toLowerCase())
                .collect(Collectors.toList());

        List<String> availableChannels = Arrays.stream(ComplianceAlertAction.values())
                .map(e -> e.name().charAt(0) + e.name().substring(1).toLowerCase())
                .collect(Collectors.toList());

        List<String> availableFrequencyUnits = Arrays.stream(FrequencyUnitEnum.values())
                .map(e -> e.name().charAt(0) + e.name().substring(1).toLowerCase())
                .collect(Collectors.toList());

        result.setAvailableScopes(availableScopes);
        result.setAvailableSeverities(availableSeverities);
        result.setAvailableMonitoringTypes(availableMonitoringTypes);
        result.setAvailableNotificationChannels(availableChannels);
        result.setAvailableFrequencyUnits(availableFrequencyUnits);

        // --- resolve scope ---
        final String resolvedScope;
        final ComplianceEntityDto resolvedEntity;
        if (scope != null && !scope.isBlank()) {
            List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(scope), availableScopes , null);
            if (!matched.isEmpty()) {
                resolvedScope = matched.get(0);
                resolvedEntity = allEntities.stream()
                        .filter(e -> e.getName().equalsIgnoreCase(resolvedScope))
                        .findFirst().orElse(null);
            } else {
                resolvedScope = null;
                resolvedEntity = null;
            }
        } else {
            resolvedScope = null;
            resolvedEntity = null;
        }
        result.setResolvedScope(resolvedScope);

        // --- resolve severity ---
        final String resolvedSeverity;
        if (severity != null && !severity.isBlank()) {
            List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(severity), availableSeverities , null);
            resolvedSeverity = matched.isEmpty() ? null : matched.get(0);
        } else {
            resolvedSeverity = null;
        }
        result.setResolvedSeverity(resolvedSeverity);

        // --- resolve monitoring type ---
        final String resolvedMonitoringType;
        if (monitoringType != null && !monitoringType.isBlank()) {
            List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(monitoringType), availableMonitoringTypes , null);
            resolvedMonitoringType = matched.isEmpty() ? null : matched.get(0);
        } else {
            resolvedMonitoringType = null;
        }
        result.setResolvedMonitoringType(resolvedMonitoringType);

        // --- resolve targets ---
        final List<String> resolvedTargets;
        List<String> availableTargets = new ArrayList<>();
        if (resolvedEntity != null) {
            availableTargets = complianceRuleService.getEntities(resolvedEntity.getClassPath(), "")
                    .stream().map(AfricinvestEntityDto::getName).collect(Collectors.toList());
            if (targetNames != null && !targetNames.isEmpty())
                resolvedTargets = AgenticUtils.resolveMatchesWithSimilaritySearch(targetNames, availableTargets , null);
            else
                resolvedTargets = new ArrayList<>();
        } else {
            resolvedTargets = new ArrayList<>();
        }
        result.setResolvedTargets(resolvedTargets);

        // --- resolve rule ---
        final String resolvedRule;
        List<String> availableRules = new ArrayList<>();
        if (resolvedEntity != null) {
            availableRules = new ArrayList<>(complianceRuleService
                    .getRulesPageByNameAndScopeId(1, 30, resolvedEntity.getId(), "").getResults())
                    .stream().map(ComplianceRuleDto::getLabel).collect(Collectors.toList());
            result.setAvailableRules(availableRules);
            if (ruleName != null && !ruleName.isBlank()) {
                List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(ruleName), availableRules , null);
                resolvedRule = matched.isEmpty() ? null : matched.get(0);
            } else {
                resolvedRule = null;
            }
        } else {
            resolvedRule = null;
        }
        result.setResolvedRule(resolvedRule);

        // --- resolve alert roles ---
        final List<String> resolvedAlertRoles;
        List<String> availableAlertRoles = new ArrayList<>();
        if (resolvedEntity != null) {
            availableAlertRoles = complianceRuleService.getAlertRoleFieldWithScopeId(resolvedEntity.getId())
                    .stream().map(ComplianceEntityFieldDto::getFieldName).collect(Collectors.toList());
            result.setAvailableAlertRoles(availableAlertRoles);
            if (alertRoleNames != null && !alertRoleNames.isEmpty())
                resolvedAlertRoles = AgenticUtils.resolveMatchesWithSimilaritySearch(alertRoleNames, availableAlertRoles , null);
            else
                resolvedAlertRoles = new ArrayList<>();
        } else {
            resolvedAlertRoles = new ArrayList<>();
        }
        result.setResolvedAlertRoles(resolvedAlertRoles);

        // --- resolve assignees ---
        List<String> availableAssignees = africinvestEntityService.getUsersFundsTeamDealsTeam("")
                .stream().map(AlertAssigneeDto::getName).collect(Collectors.toList());
        final List<String> resolvedAssignees = (assigneeNames != null && !assigneeNames.isEmpty())
                ? AgenticUtils.resolveMatchesWithSimilaritySearch(assigneeNames, availableAssignees , null)
                : new ArrayList<>();
        result.setResolvedAssignees(resolvedAssignees);

        // --- resolve notification channels ---
        final List<String> resolvedChannels = (notificationChannels != null && !notificationChannels.isEmpty())
                ? AgenticUtils.resolveMatchesWithSimilaritySearch(notificationChannels, availableChannels , null)
                : new ArrayList<>();
        result.setResolvedNotificationChannels(resolvedChannels);

        // --- resolve frequency unit ---
        final String resolvedFrequencyUnit;
        if (checkFrequencyUnit != null && !checkFrequencyUnit.isBlank()) {
            List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(checkFrequencyUnit), availableFrequencyUnits , null);
            resolvedFrequencyUnit = matched.isEmpty() ? null : matched.get(0);
        } else {
            resolvedFrequencyUnit = null;
        }

        // --- compute missing mandatory fields ---
        List<String> missingMandatory = new ArrayList<>();

        if (name == null || name.isBlank())
            missingMandatory.add("name (free text)");
        if (resolvedScope == null)
            missingMandatory.add("alertScope (options: " + availableScopes + ")");
        if (resolvedMonitoringType == null)
            missingMandatory.add("monitoringTargetingType (options: " + availableMonitoringTypes + ")");
        if (resolvedTargets.isEmpty()) {
            if (!availableTargets.isEmpty())
                missingMandatory.add("monitoringTargets (options: " + availableTargets + ")");
            else
                missingMandatory.add("monitoringTargets (resolve alertScope first to see available targets)");
        }
        if (resolvedRule == null) {
            if (!availableRules.isEmpty())
                missingMandatory.add("rule (options: " + availableRules + ")");
            else
                missingMandatory.add("rule (resolve alertScope first to see available rules)");
        }
        if (resolvedAlertRoles.isEmpty()) {
            if (!availableAlertRoles.isEmpty())
                missingMandatory.add("alertRoles (options: " + availableAlertRoles + ")");
            else
                missingMandatory.add("alertRoles (resolve alertScope first to see available roles)");
        }
        if (resolvedAssignees.isEmpty())
            missingMandatory.add("assignees (options: " + availableAssignees + ")");
        if (resolvedChannels.isEmpty())
            missingMandatory.add("notificationChannels (options: " + availableChannels + ")");
        if (startTime == null || startTime.isBlank())
            missingMandatory.add("notificationStartTime (HH:mm format, e.g. 09:00)");
        if (endTime == null || endTime.isBlank())
            missingMandatory.add("notificationEndTime (HH:mm format, e.g. 18:00)");
        if (checkFrequency == null)
            missingMandatory.add("checkFrequency (number, e.g. 30)");
        if (resolvedFrequencyUnit == null)
            missingMandatory.add("checkFrequencyUnit (options: " + availableFrequencyUnits + ")");

        result.setMissingMandatoryFields(missingMandatory);

        // --- compute missing optional fields ---
        List<String> missingOptional = new ArrayList<>();
        if (resolvedSeverity == null)
            missingOptional.add("severity (optional, default: Minor, options: " + availableSeverities + ")");
        if (description == null || description.isBlank())
            missingOptional.add("description (optional, free text)");
        if (active == null || active.isBlank())
            missingOptional.add("active (optional, default: Yes, options: Yes / No)");
        result.setMissingOptionalFields(missingOptional);

        // --- save if confirmed and nothing missing ---
        if (Boolean.TRUE.equals(confirm) && missingMandatory.isEmpty()) {
            ComplianceAlertDto dto = new ComplianceAlertDto();

            if (existingId != null) dto.setId(existingId);

            dto.setName(name);
            dto.setDescription(description);
            dto.setActive(active == null || active.isBlank()
                    || active.equalsIgnoreCase("yes")
                    || active.equalsIgnoreCase("true"));
            dto.setAlertSeverity(AlertSeverityEnum.valueOf(
                    (resolvedSeverity != null ? resolvedSeverity : "Minor").toUpperCase()));
            dto.setMonitoringTargetingType(
                    MonitoringTargetingTypeEnum.valueOf(resolvedMonitoringType.toUpperCase()));
            dto.setMonitoringTargets(
                    complianceRuleService.getEntities(resolvedEntity.getClassPath(), "")
                            .stream()
                            .filter(e -> resolvedTargets.contains(e.getName()))
                            .collect(Collectors.toSet()));
            dto.setRule(
                    new ArrayList<>(complianceRuleService
                            .getRulesPageByNameAndScopeId(1, 30, resolvedEntity.getId(), "").getResults())
                            .stream()
                            .filter(r -> r.getLabel().equalsIgnoreCase(resolvedRule))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("Rule not found: " + resolvedRule)));
            dto.setAlertRoles(
                    complianceRuleService.getAlertRoleFieldWithScopeId(resolvedEntity.getId())
                            .stream()
                            .filter(f -> resolvedAlertRoles.contains(f.getFieldName()))
                            .collect(Collectors.toSet()));
            dto.setAssignees(
                    africinvestEntityService.getUsersFundsTeamDealsTeam("")
                            .stream()
                            .filter(a -> resolvedAssignees.contains(a.getName()))
                            .collect(Collectors.toSet()));
            dto.setNotificationChannels(
                    resolvedChannels.stream()
                            .map(c -> ComplianceAlertAction.valueOf(c.toUpperCase()))
                            .collect(Collectors.toSet()));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalDate today = LocalDate.now();
            dto.setNotificationStartTime(LocalTime.parse(startTime, formatter)
                    .atDate(today).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
            dto.setNotificationEndTime(LocalTime.parse(endTime, formatter)
                    .atDate(today).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
            dto.setCheckFrequency(checkFrequency);
            dto.setCheckFrequencyUnit(FrequencyUnitEnum.valueOf(resolvedFrequencyUnit.toUpperCase()));

            result.setSavedAlert(complianceAlertService.saveComplianceAlertModel(dto));
        }

        return result;
    }

    @Override
    public ComplianceRuleCreationModelDTO prepareComplianceRule(
            String label, String scope, String description,
            List<String> criteriaFieldNames, List<String> criteriaOperators,
            List<String> criteriaValues, List<String> criteriaLogic, Boolean confirm) {
        return prepareRuleInternal(label, scope, description,
                criteriaFieldNames, criteriaOperators, criteriaValues, criteriaLogic, confirm, null);
    }

    @Override
    public ComplianceRuleCreationModelDTO modifyComplianceRule(
            String ruleName, String label, String scope, String description,
            List<String> criteriaFieldNames, List<String> criteriaOperators,
            List<String> criteriaValues, List<String> criteriaLogic, Boolean confirm) {

        // --- resolve existing rule by name ---
        List<ComplianceRuleDto> allRules = new ArrayList<>(complianceRuleService
                .getRulesPage(PageRequest.of(0, 1000), new SpecificationConfig("id", "DESC", "", ""))
                .getResults());

        List<String> availableRuleNames = allRules.stream()
                .map(ComplianceRuleDto::getLabel)
                .collect(Collectors.toList());

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(
                List.of(ruleName), availableRuleNames , null);
        if (matched.isEmpty())
            throw new RuntimeException("Rule not found: " + ruleName);

        ComplianceRuleDto existing = allRules.stream()
                .filter(r -> r.getLabel().equalsIgnoreCase(matched.get(0)))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Rule not found: " + ruleName));

        // --- merge ---
        String mergedLabel = (label != null && !label.isBlank()) ? label : existing.getLabel();
        String mergedDescription = (description != null && !description.isBlank()) ? description : existing.getDescription();
        String mergedScope = (scope != null && !scope.isBlank()) ? scope
                : (existing.getScope() != null ? existing.getScope().getName() : null);

        List<String> mergedFieldNames = criteriaFieldNames;
        List<String> mergedOperators = criteriaOperators;
        List<String> mergedValues = criteriaValues;
        List<String> mergedLogic = criteriaLogic;

        if ((criteriaFieldNames == null || criteriaFieldNames.isEmpty()) && existing.getOperandsList() != null) {
            mergedFieldNames = existing.getOperandsList().stream()
                    .map(o -> o.getField() != null ? o.getField().getFieldName() : null)
                    .collect(Collectors.toList());
            mergedOperators = existing.getOperandsList().stream()
                    .map(o -> o.getOperator() != null ? o.getOperator().getName() : null)
                    .collect(Collectors.toList());
            mergedValues = existing.getOperandsList().stream()
                    .map(o -> o.getValues() != null
                            ? o.getValues().stream().map(Object::toString).collect(Collectors.joining(","))
                            : null)
                    .collect(Collectors.toList());
            mergedLogic = existing.getOperandsList().stream()
                    .map(o -> o.getNextOperandOperation() != null ? o.getNextOperandOperation().name() : null)
                    .filter(v -> v != null)
                    .collect(Collectors.toList());
        }

        confirm = true ;
        return prepareRuleInternal(mergedLabel, mergedScope, mergedDescription,
                mergedFieldNames, mergedOperators, mergedValues, mergedLogic, confirm, existing.getId());
    }

    private ComplianceRuleCreationModelDTO prepareRuleInternal(
            String label, String scope, String description,
            List<String> criteriaFieldNames, List<String> criteriaOperators,
            List<String> criteriaValues, List<String> criteriaLogic,
            Boolean confirm, Long existingId) {

        ComplianceRuleCreationModelDTO result = new ComplianceRuleCreationModelDTO();

        // --- load candidates ---
        List<ComplianceEntityDto> allEntities = complianceRuleService.getComplianceEntityDtos();
        List<String> availableScopes = allEntities.stream()
                .map(ComplianceEntityDto::getName).collect(Collectors.toList());
        result.setAvailableScopes(availableScopes);

        // --- resolve scope ---
        final String resolvedScope;
        final ComplianceEntityDto resolvedEntity;
        if (scope != null && !scope.isBlank()) {
            List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(List.of(scope), availableScopes , null);
            if (!matched.isEmpty()) {
                resolvedScope = matched.get(0);
                resolvedEntity = allEntities.stream()
                        .filter(e -> e.getName().equalsIgnoreCase(resolvedScope))
                        .findFirst().orElse(null);
            } else {
                resolvedScope = null;
                resolvedEntity = null;
            }
        } else {
            resolvedScope = null;
            resolvedEntity = null;
        }
        result.setResolvedScope(resolvedScope);

        // --- load fields for scope ---
        List<ComplianceEntityFieldDto> scopeFields = new ArrayList<>();
        List<String> availableFields = new ArrayList<>();
        if (resolvedEntity != null) {
            scopeFields = complianceRuleService.getComplianceEntityFieldDtos(resolvedEntity.getId());
            availableFields = scopeFields.stream()
                    .map(ComplianceEntityFieldDto::getFieldName).collect(Collectors.toList());
        }
        result.setAvailableFields(availableFields);

        // --- build field details ---
        List<ComplianceFieldDetailModelDTO> fieldDetails = scopeFields.stream().map(f -> {
            List<String> ops = f.getFieldOperators() != null
                    ? f.getFieldOperators().stream()
                      .map(ComplianceOperatorDto::getName).collect(Collectors.toList())
                    : new ArrayList<>();
            List<String> possibleValues = f.getPossibleValues() != null
                    ? f.getPossibleValues() : new ArrayList<>();
            boolean isNamedEntity = Boolean.TRUE.equals(f.getNamedEntity());
            return new ComplianceFieldDetailModelDTO(f.getFieldName(), ops, possibleValues, isNamedEntity);
        }).collect(Collectors.toList());
        result.setFieldDetails(fieldDetails);

        // --- resolve operands ---
        List<ComplianceRuleOperandDto> resolvedOperands = new ArrayList<>();
        List<ComplianceRuleOperandInputDTO> resolvedOperandsSummary = new ArrayList<>();

        if (criteriaFieldNames != null && !criteriaFieldNames.isEmpty() && resolvedEntity != null) {
            for (int i = 0; i < criteriaFieldNames.size(); i++) {
                String fieldInput = criteriaFieldNames.get(i);
                String operatorInput = criteriaOperators != null && criteriaOperators.size() > i
                        ? criteriaOperators.get(i) : null;
                String valueInput = criteriaValues != null && criteriaValues.size() > i
                        ? criteriaValues.get(i) : null;
                String logicInput = criteriaLogic != null && criteriaLogic.size() > i
                        ? criteriaLogic.get(i) : null;

                // resolve field
                List<String> matchedField = AgenticUtils.resolveMatchesWithSimilaritySearch(
                        List.of(fieldInput), availableFields , null);
                if (matchedField.isEmpty()) continue;
                String resolvedFieldName = matchedField.get(0);

                ComplianceEntityFieldDto fieldDto = scopeFields.stream()
                        .filter(f -> f.getFieldName().equalsIgnoreCase(resolvedFieldName))
                        .findFirst().orElse(null);
                if (fieldDto == null) continue;

                // resolve operator
                List<String> availableOps = fieldDto.getFieldOperators() != null
                        ? fieldDto.getFieldOperators().stream()
                          .map(ComplianceOperatorDto::getName).collect(Collectors.toList())
                        : new ArrayList<>();
                String resolvedOperator = null;
                if (operatorInput != null) {
                    List<String> matchedOp = AgenticUtils.resolveMatchesWithSimilaritySearch(
                            List.of(operatorInput), availableOps , null);
                    resolvedOperator = matchedOp.isEmpty() ? null : matchedOp.get(0);
                }

                ComplianceOperatorDto operatorDto = null;
                if (resolvedOperator != null) {
                    final String finalOp = resolvedOperator;
                    operatorDto = fieldDto.getFieldOperators().stream()
                            .filter(op -> op.getName().equalsIgnoreCase(finalOp))
                            .findFirst().orElse(null);
                }

                // resolve values
                List<Object> resolvedValues = new ArrayList<>();
                if (valueInput != null && !valueInput.isBlank()) {
                    List<String> inputValues = Arrays.stream(valueInput.split(","))
                            .map(String::trim).collect(Collectors.toList());

                    if (fieldDto.getPossibleValues() != null && !fieldDto.getPossibleValues().isEmpty()) {
                        resolvedValues = new ArrayList<>(AgenticUtils.resolveMatchesWithSimilaritySearch(
                                inputValues, fieldDto.getPossibleValues(), null) );
                    } else if (Boolean.TRUE.equals(fieldDto.getNamedEntity())
                            && fieldDto.getParameterTypes() != null) {
                        List<AfricinvestEntityDto> params = complianceRuleService
                                .getParameters("", fieldDto.getParameterTypes());
                        List<String> paramNames = params.stream()
                                .map(AfricinvestEntityDto::getName).collect(Collectors.toList());
                        List<String> resolvedNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                                inputValues, paramNames , null);
                        resolvedValues = params.stream()
                                .filter(p -> resolvedNames.contains(p.getName()))
                                .map(p -> (Object) p.getId())
                                .collect(Collectors.toList());
                    } else {
                        resolvedValues = new ArrayList<>(inputValues);
                    }
                }

                // resolve logic
                RuleOperatorEnum logic = null;
                if (logicInput != null) {
                    List<String> availableLogic = Arrays.stream(RuleOperatorEnum.values())
                            .map(Enum::name).collect(Collectors.toList());
                    List<String> matchedLogic = AgenticUtils.resolveMatchesWithSimilaritySearch(
                            List.of(logicInput), availableLogic , null );
                    if (!matchedLogic.isEmpty())
                        logic = RuleOperatorEnum.valueOf(matchedLogic.get(0).toUpperCase());
                }

                // build operand dto
                ComplianceRuleOperandDto operandDto = new ComplianceRuleOperandDto();
                operandDto.setField(fieldDto);
                operandDto.setOperator(operatorDto);
                operandDto.setValues(resolvedValues);
                operandDto.setNextOperandOperation(logic);
                operandDto.setSortRank(i);
                resolvedOperands.add(operandDto);

                resolvedOperandsSummary.add(new ComplianceRuleOperandInputDTO(
                        resolvedFieldName,
                        resolvedOperator,
                        resolvedValues.stream().map(Object::toString).collect(Collectors.toList()),
                        logic != null ? logic.name() : null,
                        null));
            }
        }
        result.setResolvedOperands(resolvedOperandsSummary);

        // --- compute missing mandatory fields ---
        List<String> missingMandatory = new ArrayList<>();

        if (label == null || label.isBlank())
            missingMandatory.add("label (mandatory — free text, please provide a name for this rule)");

        if (resolvedScope == null)
            missingMandatory.add("scope (mandatory — options: " + availableScopes + ")");

        if (resolvedOperands.isEmpty()) {
            if (resolvedScope == null) {
                missingMandatory.add("criteria (resolve scope first to see available fields)");
            } else if (!availableFields.isEmpty()) {
                StringBuilder criteriaGuide = new StringBuilder(
                        "criteria — at least one required. Available fields:\n");
                for (ComplianceEntityFieldDto f : scopeFields) {
                    criteriaGuide.append("  - ").append(f.getFieldName());
                    if (f.getFieldOperators() != null && !f.getFieldOperators().isEmpty()) {
                        criteriaGuide.append(" | operators: ")
                                .append(f.getFieldOperators().stream()
                                        .map(ComplianceOperatorDto::getName)
                                        .collect(Collectors.joining(", ")));
                    }
                    if (f.getPossibleValues() != null && !f.getPossibleValues().isEmpty()) {
                        criteriaGuide.append(" | possible values: ")
                                .append(String.join(", ", f.getPossibleValues()));
                    } else if (Boolean.TRUE.equals(f.getNamedEntity())) {
                        criteriaGuide.append(" | values: search by name");
                    } else {
                        criteriaGuide.append(" | values: free text");
                    }
                    criteriaGuide.append("\n");
                }
                missingMandatory.add(criteriaGuide.toString());
            }
        }

        result.setMissingMandatoryFields(missingMandatory);

        // --- save if confirmed and nothing missing ---
        if (Boolean.TRUE.equals(confirm) && missingMandatory.isEmpty()) {
            ComplianceRuleDto dto = new ComplianceRuleDto();
            if (existingId != null) dto.setId(existingId);
            dto.setLabel(label);
            dto.setDescription(description);
            dto.setScope(resolvedEntity);
            dto.setOperandsList(resolvedOperands);
            result.setSavedRule(complianceRuleService.saveRuleModel(dto));
        }

        return result;
    }
}