
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE SingularValue MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Event MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Address MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeMembership MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Action MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ActionFollowUp MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Activity MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE WorkflowRule MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE WorkflowInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE WorkflowDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE WorkCategory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Visit MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Vehicle MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ValuationHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ValidationRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Unit MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE UserProfile MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TransitionSnapshot MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TransitionItem MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateRule MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateInstanceMatching MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateGroup MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateDefaultAllocation MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TemplateData MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Template MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TeamMemberInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TeamMember MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TeamGroup MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TeamDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TaskFormFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TaskFormDealFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE TaskFormCompanyFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE SubmittedForm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE SubIcApproval MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE StatusModificationRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE StatusGroup MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Status MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Stakeholder MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE SpecificMetricMeta MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE SiteLocation MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Signature MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingStats MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingSPVStats MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingSPV MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingSimpleParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingRecord MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingEventHeader MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingEvent MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ShareholdingCapitalIncreaseParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Shareholding MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Shareholder MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE RoleBasedAccessConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ResetPasswordRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE RiskRating MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ReportingFilter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Relation MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ReceivableAndInvestmentCashflowTypeMatching MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Receivable MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Rates MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessStepDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessMandatoryFieldsDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessInstanceReachedStep MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessInstanceReachedFieldsForm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessInstanceReachedCheckList MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessInstanceReachedArtifact MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessCommentReply MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessComment MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessChecklistDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessArtifactInstanceVersion MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ProcessArtifactDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PresenceFormTopic MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PresenceForm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PortfolioPerformanceSimulationHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PortfolioHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PortalComparatorConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE PortalComparatorBloc MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Phone MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OverviewFieldsStatusConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OverviewFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OtherTeam MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OtherParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OtherFund MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OtherDealParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE OtherCompanyParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Office MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Notification MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE NoticeReportConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Notice MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MoreInformationRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MonthlyTimeSheet MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricTemplateInstanceReview MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricTemplateInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricSection MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricRule MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricComparatorOperationBloc MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricComparatorIndicatorBloc MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricComparatorConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricComparatorChartConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MetricComparatorBloc MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Metric MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MessageNotification MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MeetingCategory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Meeting MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ManagementFeesConfigurationPerYear MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MainTerm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MainPageConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE MailConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE LocationParticipation MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE LoanPortion MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE LoanConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Loan MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Loan MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE KYCInvestor MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE KycContact MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE KeyFigures MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE IPAddressRestrictionConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE InvestorPortalUser MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE InvestorPortalAccessToken MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE InvestorCashflowType MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE InvestmentEntity MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE InvestementCashflowType MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Incident MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImportTask MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImportMatching MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImportActionsTask MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImpactDataIndicatorValue MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImpactDataIndicator MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ImpactAccidents MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ICApprovalInstrumentType MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE IcApproval MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE HeldHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE GlobalParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE GICSParticipation MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundShareholding MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundMeeting MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundGridHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundDocumentCategoryAccess MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundDocumentAccessConfig MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundContacts MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FundCashflow MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Forex MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialType MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialSPV MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialDashboardMetric MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialComparisonParameters MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialComparisonBloc MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FinancialChartsDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FieldsConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE field_option MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FicheESG MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE FeesHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Fees MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ExtraValue MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ExtraDocumentInfo MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ExpectedExitsOutlook MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ExitTerm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ExitOutlook MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ESGActionPlanHistory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ESGActionPlan MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE EntityConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Enhancement MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE EdmCategory MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Document MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DynamicStatusModificationRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DynamicRoleBasedAccessConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DynamicLifeCycle MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DynamicFundTeam MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DynamicDealTeam MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DrawdownSubTypeRecord MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DrawdownSubType MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DrawdownDistributionStats MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DrawdownDistributionShareholdingStats MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DrawdownDistributionCumulative MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Drawdown MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DisplayConfig MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DeliverableTaskRequest MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DeliverablePeriodTaskInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DeliverablePeriodIdentifier MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DelegationTask MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DefaultParameterConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DealTeam MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DealStatus MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DealLifeCycle MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DealDynamicParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Deal MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardStatistic MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardPtfCompaniesData MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardMapPipelineCompanies MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardLastPipelineChanges MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardChart MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DailyTimeSheet MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CustomWorkflow MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE REVINFO MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CustomForm MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE custom_field_set MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE custom_field MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CustomChecklist MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Currency MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CrossFormula MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ContactInfo MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ContactEmail MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ConflictingFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ConflictedOutlookContact MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ConfigurableOverviewFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceRuleOperand MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceRule MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceEntityField MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceEntity MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceAlert MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComparatorParameters MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComparatorChartPoint MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyStatusDefinition MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyStatusConfig MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyProfileMetricConfig MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyProfile MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyPortalUser MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyMetricResponsible MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyKeyDateParameter MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyKeyDate MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CompanyCustomIndicator MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteMembership MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeUserMembership MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeTopic MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeParticipant MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeOperation MODIFY id int AUTO_INCREMENT;
ALTER TABLE CommitteeMember MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeMeeting MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CommitteeFollowUp MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Comment MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CoInvestor MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CheckListItem MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ChecklistInstance MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ChecklistData MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CheckList MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ChatEntity MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Certification MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CategorySpreadsheetConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CashflowParametersConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CashflowFields MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CapTable MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Capitalization MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CapitalCallAndDist MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE BenificialOwner MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE BehavioralConfiguration MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE BankAccount MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Assignee MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE AnnualTimeSheet MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Alert MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE AIUserLogInfo MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE AffinityUser MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE AffinityTask MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Affiliate MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ComplianceOperator MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE EmailEmission MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE Email MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE EntityChangeLogEvent MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE CustomGridsterItem MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardLayout MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE ReportingWidgetConfig MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE DashboardLayoutTemplate MODIFY id bigint AUTO_INCREMENT;
ALTER TABLE HostAccessToken MODIFY id bigint AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;

--     FIRST SECTION END

update AfricainvestSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM Contact
        UNION ALL
        SELECT MAX(ID) as ID FROM ai_users
        UNION ALL
        SELECT MAX(ID) as ID FROM Company
        UNION ALL
        SELECT MAX(ID) as ID FROM FundRaising
        UNION ALL
        SELECT MAX(ID) as ID FROM Investor
        UNION ALL
        SELECT MAX(ID) as ID FROM Tag
        UNION ALL
        SELECT MAX(ID) as ID FROM Fund
        UNION ALL
        SELECT MAX(ID) as ID FROM SPV
        UNION ALL
        SELECT 0
    )AS subquery)+11
where true;
update FinancialSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM FinancialClassic
        UNION ALL
        SELECT MAX(ID) as ID FROM FinancialBanking
        UNION ALL
        SELECT MAX(ID) as ID FROM FinancialInsurance
        UNION ALL select 0
    )AS subquery)+11
where true;
update ChecklistSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM ComplianceCheckList
        UNION ALL
        SELECT MAX(ID) as ID FROM ExitCheckList
        UNION ALL
        SELECT MAX(ID) as ID FROM DisbursementCheckList
        UNION ALL
        SELECT MAX(ID) as ID FROM SigingCheckList
        UNION ALL select 0
    )AS subquery)+11
where true;
update GICSSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM Industry
        UNION ALL
        SELECT MAX(ID) as ID FROM Sector
        UNION ALL
        SELECT MAX(ID) as ID FROM SubIndustry
        UNION ALL
        SELECT MAX(ID) as ID FROM GroupIndustry
        UNION ALL select 0
    )AS subquery)+11
where true;
update EmailParamsSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM AlertEmailParams
        UNION ALL
        SELECT MAX(ID) as ID FROM ReceivableEmailParams
        UNION ALL select 0
    )AS subquery)+11
where true;

update FinancialStatementSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM CashflowsStatement
        UNION ALL
        SELECT MAX(ID) as ID FROM ChangesInNetAssetsStatement
        UNION ALL
        SELECT MAX(ID) as ID FROM ComprehensiveIncomeStatement
        UNION ALL
        SELECT MAX(ID) as ID FROM FinancialPositionStatement
        UNION ALL select 0
    )AS subquery)+11
where true;

update ImpactDataSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM ImpactBanking
        UNION ALL
        SELECT MAX(ID) as ID FROM ImpactClassic
        UNION ALL
        SELECT MAX(ID) as ID FROM ImpactInsurance
        UNION ALL select 0
    )AS subquery)+11
where true;

update ParameterSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM InvestmentTypeParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM OrderedParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM SynonymParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM ActionPlanCategoryParameter
        UNION ALL
        SELECT MAX(ID) as ID FROM Parameter
        UNION ALL select 0
    )AS subquery)+11
where true;


update TaskSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM ChecklistTask
        UNION ALL
        SELECT MAX(ID) as ID FROM DeliverableTaskDispatch
        UNION ALL
        SELECT MAX(ID) as ID FROM DeliverableTaskInstance
        UNION ALL
        SELECT MAX(ID) as ID FROM DeliverableTaskInstanceValidation
        UNION ALL
        SELECT MAX(ID) as ID FROM DynamicMoreInformationRequest
        UNION ALL
        SELECT MAX(ID) as ID FROM DynamicValidationRequest
        UNION ALL
        SELECT MAX(ID) as ID FROM FillFieldsFormTask
        UNION ALL
        SELECT MAX(ID) as ID FROM ManualTask
        UNION ALL
        SELECT MAX(ID) as ID FROM UpdateDocumentRequest
        UNION ALL
        SELECT MAX(ID) as ID FROM UpdateTask
        UNION ALL
        SELECT MAX(ID) as ID FROM UploadArtifactTask
        UNION ALL
        SELECT MAX(ID) as ID FROM ValidationArtifactTask
        UNION ALL
        SELECT MAX(ID) as ID FROM DealRuleAlertNotification
        UNION ALL
        SELECT MAX(ID) as ID FROM ValidationChecklistTask
        UNION ALL
        SELECT MAX(ID) as ID FROM ValidationFieldsFormTask
        UNION ALL
        SELECT MAX(ID) as ID FROM ValidationStepTask
        UNION ALL
        SELECT 1
    )AS subquery)+11
where true;
update AssigneeSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM AlertAssignee
        UNION ALL
        SELECT 0
    )AS subquery)+11
where true;


update LocationSequence
set next_val = (SELECT MAX(ID) FROM
    (
        SELECT MAX(ID) as ID FROM Delegation
        UNION ALL
        SELECT MAX(ID) as ID FROM Country
        UNION ALL
        SELECT MAX(ID) as ID FROM Governorate
        UNION ALL
        SELECT MAX(ID) as ID FROM Region
        UNION ALL
        SELECT MAX(ID) as ID FROM SubRegion
        UNION ALL
        SELECT MAX(ID) as ID FROM Location
        UNION ALL select 0
    )AS subquery)+11
where true;