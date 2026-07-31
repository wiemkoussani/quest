package com.africinvest.erp.agentic.tool.compliance;

import com.africinvest.erp.agentic.model.compliance.*;
import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.customRule.ComplianceAlertDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

    public interface ComplianceTool {

        @Tool(description = """
                Returns the list of compliance alerts.
                Trigger: user asks about compliance alerts, their scope, assignees, rules or descriptions.
                Covers: name, scope (monitoring target type), rule of activation, assignees, description.
                """)
        List<ComplianceAlertEventModelDTO> getComplianceAlerts();

        @Tool(description = """
                Returns the list of compliance rules.
                Trigger: user asks about compliance rules, their scope, creator or related fields.
                Covers: rule name, created by, scope, related fields.
                """)
        List<ComplianceRuleEventModelDTO> getComplianceRules();

        @Tool(description = """
                CREATE or SAVE a compliance alert.
                Call this when user wants to create a compliance alert, whether they provide all fields or just some.
                All parameters are optional — pass whatever the user provided, null for the rest.
                The tool resolves provided values using similarity search against valid candidates.
                Returns a ComplianceAlertCreationModelDTO containing:
                  - resolved values for what the user provided
                  - available options for fields not yet filled or unresolved
                  - missingMandatoryFields: list of fields still required before saving
                  - missingOptionalFields: list of optional fields not yet provided with their possibilities
                  - savedAlert: populated only when confirm=true and all mandatory fields are resolved
                If missingMandatoryFields is not empty, present them to the user with their available options.
                If missingMandatoryFields is empty, show summary to user and ask for confirmation.
                Once user confirms, call this again with all same values and confirm=true.
                If savedAlert is not null in response, inform user the alert was created successfully.
                NEVER pass confirm=true if missingMandatoryFields is not empty.
                NEVER show ids, classPath, or raw enum values to the user.
                """)
        ComplianceAlertCreationModelDTO prepareComplianceAlert(
                @ToolParam(description = "Alert name typed by user, or null") String name,
                @ToolParam(description = "Alert scope typed by user, or null") String scope,
                @ToolParam(description = "Severity typed by user (e.g. minor, critical), or null") String severity,
                @ToolParam(description = "Description typed by user, or null") String description,
                @ToolParam(description = "Active status typed by user (yes/no/true/false), or null") String active,
                @ToolParam(description = "Monitoring type typed by user (exclude/restrict), or null") String monitoringType,
                @ToolParam(description = "Monitoring target names typed by user, or null") List<String> targetNames,
                @ToolParam(description = "Rule name typed by user, or null") String ruleName,
                @ToolParam(description = "Alert role field names typed by user, or null") List<String> alertRoleNames,
                @ToolParam(description = "Assignee names typed by user, or null") List<String> assigneeNames,
                @ToolParam(description = "Notification channels typed by user (email/alert), or null") List<String> notificationChannels,
                @ToolParam(description = "Notification start time typed by user (HH:mm), or null") String startTime,
                @ToolParam(description = "Notification end time typed by user (HH:mm), or null") String endTime,
                @ToolParam(description = "Check frequency number typed by user, or null") Float checkFrequency,
                @ToolParam(description = "Check frequency unit typed by user (minute/hour/day/week/month), or null") String checkFrequencyUnit,
                @ToolParam(description = "Pass true only when user has explicitly confirmed the summary and all mandatory fields are resolved") Boolean confirm);

        @Tool(description = """
                MODIFY an existing compliance alert.
                Trigger: user wants to update, change, or modify an existing compliance alert.
                The user provides the alert name to identify it, and only the fields they want to change.
                pass null for fields the user did not mention.
                Resolves provided values using similarity search against valid candidates
                NEVER show ids, classPath, or raw enum values to the user.
                """)
        ComplianceAlertCreationModelDTO modifyComplianceAlert(
                @ToolParam(description = "Name of the existing alert to modify — mandatory") String alertName,
                @ToolParam(description = "New name, or null to keep existing") String name,
                @ToolParam(description = "New scope, or null to keep existing") String scope,
                @ToolParam(description = "New severity, or null to keep existing") String severity,
                @ToolParam(description = "New description, or null to keep existing") String description,
                @ToolParam(description = "New active status yes/no, or null to keep existing") String active,
                @ToolParam(description = "New monitoring type exclude/restrict, or null to keep existing") String monitoringType,
                @ToolParam(description = "New monitoring target names, or null to keep existing") List<String> targetNames,
                @ToolParam(description = "New rule name, or null to keep existing") String ruleName,
                @ToolParam(description = "New alert role field names, or null to keep existing") List<String> alertRoleNames,
                @ToolParam(description = "New assignee names, or null to keep existing") List<String> assigneeNames,
                @ToolParam(description = "New notification channels email/alert, or null to keep existing") List<String> notificationChannels,
                @ToolParam(description = "New notification start time HH:mm, or null to keep existing") String startTime,
                @ToolParam(description = "New notification end time HH:mm, or null to keep existing") String endTime,
                @ToolParam(description = "New check frequency number, or null to keep existing") Float checkFrequency,
                @ToolParam(description = "New check frequency unit, or null to keep existing") String checkFrequencyUnit,
                @ToolParam(description = "Pass true only after user explicitly confirmed the summary") Boolean confirm);


        @Tool(description = """
        CREATE or SAVE a compliance rule.
        Call this when user wants to create a compliance rule, whether they provide all fields or just some.
        All parameters are optional — pass whatever the user provided, null for the rest.
        The tool resolves provided values using similarity search against valid candidates.
        Returns a ComplianceRuleCreationModelDTO containing:
          - resolvedScope: the matched scope name
          - resolvedOperands: list of resolved criteria with field, operator and values
          - availableScopes: valid scope options — show to user if scope is missing or unresolved
          - availableFields: valid field names for chosen scope — show to user if criteria is missing
          - fieldDetails: for each field its available operators and possible values — ALWAYS present this to user when asking for criteria
          - missingMandatoryFields: list of fields still required before saving — present each one to user with its available options
          - savedRule: populated only when confirm=true and all mandatory fields are resolved
        If missingMandatoryFields is not empty, present them to the user with their available options from fieldDetails.
        If missingMandatoryFields is empty, show summary to user and ask for confirmation.
        Once user confirms, call this again with all same values and confirm=true.
        If savedRule is not null in response, inform user the rule was created successfully.
        NEVER pass confirm=true if missingMandatoryFields is not empty.
        NEVER show ids, classPath, or raw enum values to the user.
        NEVER fabricate field names, operators or values — they all come from this tool response.
        """)
        ComplianceRuleCreationModelDTO prepareComplianceRule(
                @ToolParam(description = "Rule label, or null") String label,
                @ToolParam(description = "Rule scope typed by user, or null") String scope,
                @ToolParam(description = "Description, or null") String description,
                @ToolParam(description = "Criteria field names in order, or null") List<String> criteriaFieldNames,
                @ToolParam(description = "Operator for each criteria in same order, or null") List<String> criteriaOperators,
                @ToolParam(description = "Values for each criteria in same order, comma-separated per entry, or null") List<String> criteriaValues,
                @ToolParam(description = "Logic between criteria AND/OR, one less than criteria count, or null") List<String> criteriaLogic,
                @ToolParam(description = "Pass true only when user has explicitly confirmed the summary and all mandatory fields are resolved") Boolean confirm);

        @Tool(description = """
                MODIFY an existing compliance rule.
                Trigger: user wants to update or change an existing compliance rule.
                Resolves rule by name using similarity search.
                Pass null for fields not being changed — existing values are kept.
                NEVER show ids or raw enum values to the user.
                """)
        ComplianceRuleCreationModelDTO modifyComplianceRule(
                @ToolParam(description = "Name of the existing rule to modify — mandatory") String ruleName,
                @ToolParam(description = "New label, or null to keep existing") String label,
                @ToolParam(description = "New scope, or null to keep existing") String scope,
                @ToolParam(description = "New description, or null to keep existing") String description,
                @ToolParam(description = "New criteria field names, or null to keep existing") List<String> criteriaFieldNames,
                @ToolParam(description = "New operators in same order, or null to keep existing") List<String> criteriaOperators,
                @ToolParam(description = "New values in same order comma-separated, or null to keep existing") List<String> criteriaValues,
                @ToolParam(description = "New logic between criteria, or null to keep existing") List<String> criteriaLogic,
                @ToolParam(description = "Pass true only after user confirmed summary") Boolean confirm);
    }

