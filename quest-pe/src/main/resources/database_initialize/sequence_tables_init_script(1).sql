update AfricainvestSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM Contact
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ai_users
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Company
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM FundRaising
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Investor
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Tag
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Fund
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM SPV
                      UNION ALL
                      SELECT 0) AS subquery) + 11
where true;
update FinancialSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM FinancialClassic
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM FinancialBanking
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM FinancialInsurance
                      UNION ALL
                      select 0) AS subquery) + 11
where true;
update ChecklistSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM ComplianceCheckList
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ExitCheckList
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DisbursementCheckList
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM SigingCheckList
                      UNION ALL
                      select 0) AS subquery) + 11
where true;
update GICSSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM Industry
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Sector
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM SubIndustry
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM GroupIndustry
                      UNION ALL
                      select 0) AS subquery) + 11
where true;
update EmailParamsSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM AlertEmailParams
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ReceivableEmailParams
                      UNION ALL
                      select 0) AS subquery) + 11
where true;

update FinancialStatementSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM CashflowsStatement
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ChangesInNetAssetsStatement
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ComprehensiveIncomeStatement
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM FinancialPositionStatement
                      UNION ALL
                      select 0) AS subquery) + 11
where true;

update ImpactDataSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM ImpactBanking
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ImpactClassic
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ImpactInsurance
                      UNION ALL
                      select 0) AS subquery) + 11
where true;

update ParameterSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM InvestmentTypeParameter
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM OrderedParameter
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM SynonymParameter
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ActionPlanCategoryParameter
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Parameter
                      UNION ALL
                      select 0) AS subquery) + 11
where true;


update TaskSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM ChecklistTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DeliverableTaskDispatch
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DeliverableTaskInstance
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DeliverableTaskInstanceValidation
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DynamicMoreInformationRequest
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DynamicValidationRequest
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM FillFieldsFormTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ManualTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM UpdateDocumentRequest
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM UpdateTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM UploadArtifactTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ValidationArtifactTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM DealRuleAlertNotification
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ValidationChecklistTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ValidationFieldsFormTask
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM ValidationStepTask
                      UNION ALL
                      SELECT 1) AS subquery) + 11
where true;
update AssigneeSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM AlertAssignee
                      UNION ALL
                      SELECT 0) AS subquery) + 11
where true;


update LocationSequence
set next_val = (SELECT MAX(ID)
                FROM (SELECT MAX(ID) as ID
                      FROM Delegation
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Country
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Governorate
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Region
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM SubRegion
                      UNION ALL
                      SELECT MAX(ID) as ID
                      FROM Location
                      UNION ALL
                      select 0) AS subquery) + 11
where true;