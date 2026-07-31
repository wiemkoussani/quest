/*INSERT OVERVIEW-FIELDS*/
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (1, 'Company Name', '2023-09-08 10:21:49.0', 0, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (2, 'Short Name', '2023-09-08 10:21:49.0', 1, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (3, 'Alias', '2023-09-08 10:21:49.0', 2, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (4, 'Company Logo', '2023-09-08 10:21:49.0', 84, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (5, 'Dropbox Link', '2023-09-08 10:21:49.0', 52, 0, 2, 'FUND.DROPBOX_LINK', NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (6, 'Parent group', '2023-09-08 10:21:49.0', 3, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (7, 'Monitoring category', '2023-09-08 10:21:49.0', 4, 1, 0, 'COMPANY.MONITORING_CATEGORY',
        'dealCompanyDashboard.monitoringCategory', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (8, 'Address', '2023-09-08 10:21:49.0', 55, 1, 1, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (9, 'Financial/ESG Sector', '2023-09-08 10:21:49.0', 63, 1, NULL, 'COMPANY.FINANCIAL_SECTOR',
        'dealCompanyDashboard.finacialEsgSector', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (10, 'Countries of Operation', '2023-09-08 10:21:49.0', 104, 1, 1, 'Countries of Operation',
        NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (11, 'Company Description', '2023-09-08 10:21:49.0', 86, 1, 3, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (12, 'Sector (GICS)', '2023-09-08 10:21:49.0', 109, 1, 3, 'DEAL.SECTORS',
        'aboutTheCompany.treeSectors', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (13, 'Female Led', '2023-09-08 10:21:49.0', 106, NULL, 2, NULL,
        'dealCompanyDashboard.femaleLed', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (14, 'Youth Led', '2023-09-08 10:21:49.0', 107, NULL, 2, NULL,
        'dealCompanyDashboard.youthLed', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (15, 'SPV', '2023-09-08 10:21:49.0', 51, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (16, 'Business Model Type', '2023-09-08 10:21:49.0', 85, 1, 2, 'COMPANY.BUSINESS_MODEL_TYPE',
        'dealCompanyDashboard.businessModelType', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (17, 'Group Industry (GICS)', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.GROUP_INDUSTRY_GICS', 'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (18, 'Industry (GICS)', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.INDUSTRY_GICS',
        'dealCompanyDashboard.industry', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (19, 'Sub-Industry (GICS)', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.SUB_INDUSTRY_GICS', 'dealCompanyDashboard.subIndustry', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (20, 'Website', '2023-09-08 10:21:49.0', 57, 1, 2, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (21, 'Operation Type', '2023-09-08 10:21:49.0', 7, 0, 12,
        'EDIT_DEAL_COMPANY_OVERVIEW.OPERATION_TYPE', NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (22, 'Source Type', '2023-09-08 10:21:49.0', 47, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (23, 'Source Name', '2023-09-08 10:21:49.0', 49, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (25, 'Seller', '2023-09-08 10:21:49.0', 48, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (26, 'Interested LPs', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.INTERESTED_LPS',
        'dealCompanyDashboard.InterestedLPs', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (27, 'Ekuity Capital Representative', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.EKUITY_CAPITAL', 'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (28, 'Expected Investment date', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.EXPECTED_INVESTEMENT', 'dealCompanyDashboard.staticKeyDates', 2);
# INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
#                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
# VALUES (29, 'Investment date', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
#         'dealCompanyDashboard.staticKeyDates', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (30, 'Associate', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.ASSOCIATE',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (31, 'Analyst', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.ANALYST',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (32, 'Comment', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.COMMENT',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (33, 'Reason for rejection', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.REASON_REJECTION', 'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (34, 'Confidential', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'COMPANY.CONFIDENTIAL',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (35, 'As of Date', '2023-09-08 10:21:49.0', 28, 0, NULL, NULL,
        'editDealCompanyOverview.asOfDate', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (36, 'Currency', '2023-09-08 10:21:49.0', 6, 0, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (37, 'Pre-money Valuation', '2023-09-08 10:21:49.0', 30, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (38, 'Post Money Valuation', '2023-09-08 10:21:49.0', 31, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (39, 'Revenue', '2023-09-08 10:21:49.0', 97, NULL, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (40, 'ebitda', '2023-09-08 10:21:49.0', 33, NULL, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (41, 'Net Income', '2023-09-08 10:21:49.0', 34, 0, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (42, 'Net Equity', '2023-09-08 10:21:49.0', 35, NULL, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (43, 'Net Debt', '2023-09-08 10:21:49.0', 36, 0, 13, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (44, 'Total Assets', '2023-09-08 10:21:49.0', 37, 0, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (45, 'Salaries', '2023-09-08 10:21:49.0', NULL, NULL, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (46, 'Number of employees', '2023-09-08 10:21:49.0', 39, 0, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (47, 'Turnover', '2023-09-08 10:21:49.0', 40, 0, 8, 'COMPANY.TURNOVER',
        'dealCompanyDashboard.Turnover', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (48, 'Cash In (in FCY)', '2023-09-08 10:21:49.0', 11, 0, 17, 'DEAL_AND_COMPANY.CASH_IN',
        NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (49, 'Cash Out (in FCY)', '2023-09-08 10:21:49.0', 12, 0, 17, 'DEAL_AND_COMPANY.CASH_OUT',
        NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (50, 'Anticipated ownership(%)', '2023-09-08 10:21:49.0', NULL, NULL, 17, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (51, 'Sales', '2023-09-08 10:21:49.0', 32, 0, 10, 'DEAL.SALES', 'dealCompanyDashboard.sales',
        2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (53, 'P/E', '2023-09-08 10:21:49.0', 42, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (54, 'P/B', '2023-09-08 10:21:49.0', 43, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (55, 'Comments', '2023-09-08 10:21:49.0', 44, 0, 10, 'DEAL.COMMENTS', NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (57, 'Business Description', '2023-09-08 10:21:49.0', 65, 0, 16, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (59, 'Sought transaction', '2023-09-08 10:21:49.0', 20, 0, 16, NULL,
        'dealCompanyDashboard.soughtTransaction', 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (60, 'Approved transaction', '2023-09-08 10:21:49.0', 21, NULL, 16, NULL,
        'dealCompanyDashboard.descriptionApprovedTransaction', 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (61, 'Investment Thesis', '2023-09-08 10:21:49.0', 16, 0, 16, NULL, NULL, 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (62, 'Impact Thesis', '2023-09-08 10:21:49.0', 91, NULL, 16, NULL, NULL, 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (63, 'Sourcing Context', '2023-09-08 10:21:49.0', 17, 0, 16, NULL,
        'dealCompanyDashboard.sourcingContext', 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (64, 'Use of funds', '2023-09-08 10:21:49.0', 18, 0, 16, NULL, NULL, 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (65, 'Identified risks', '2023-09-08 10:21:49.0', 19, 0, 16, NULL, NULL, 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (66, 'Indicative Shareholding', '2023-09-08 10:21:49.0', 75, 1, 16, NULL,
        'dealCompanyDashboard.indicativeShareholding', 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (67, 'KPIs', '2023-09-08 10:21:49.0', 108, NULL, 16, NULL, 'dealCompanyDashboard.KPIs', 0);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (68, 'key Stakeholders', '2023-09-08 10:21:49.0', 87, 1, 16, 'COMPANY.KEY_STAKEHOLDERS',
        'dealCompanyDashboard.shareholdersAgreement', 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (69, 'Shareholders Agreement', '2023-09-08 10:21:49.0', NULL, NULL, 13,
        'DEAL.SHAREHOLDERS_AGREEMENT', 'dealCompanyDashboard.shareholdersAgreement', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (70, 'Loan Agreement', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.LOAN_AGREEMENT',
        'dealCompanyDashboard.loanAgreement', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (71, 'Year of start activity', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticKeyDates', 2);
# INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
#                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
# VALUES (73, 'Year of identification', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
#         'dealCompanyDashboard.staticKeyDates', 2);
# INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
#                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
# VALUES (75, 'Incorporation date', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
#         'dealCompanyDashboard.staticKeyDates', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (77, 'IC Approval', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL,
        'dealCompanyDashboard.ICApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (78, 'Date', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (79, 'Equity (in LCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (81, 'Quasi-Equity (in LCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (83, 'Total (in LCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (85, 'Equity (in FCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (86, 'Quasi-Equity (in FCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (87, 'Total (in FCY)', '2023-09-08 10:21:49.0', NULL, NULL, 13, NULL,
        'dealCompanyDashboard.staticIcApproval', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (89, 'Fund Investment Size (In FCY)', '2023-09-08 10:21:49.0', 10, 0, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (90, 'Total Transaction Size (In FCY)', '2023-09-08 10:21:49.0', 80, 0, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (91, 'Potential Follow-on Invest.(In FCY)', '2023-09-08 10:21:49.0', 79, 0, 19, NULL,
        'editDealCompanyOverview.potentialFollow-onInvest', 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (92, 'Ticket size', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL_AND_COMPANY.TICKET_SIZE',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (93, 'Transaction', '2023-09-08 10:21:49.0', NULL, NULL, 13, 'DEAL.TRANSACTION',
        'dealCompanyDashboard.ctkdFields', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (94, 'Deal Owner', '2023-09-08 10:21:49.0', 50, 0, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (96, 'Office in charge', '2023-09-08 10:21:49.0', 53, 1, 1, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (97, 'Investment Range', '2023-09-08 10:21:49.0', 96, NULL, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (110, 'City', '2023-09-08 10:21:49.0', 88, 1, 1, NULL, NULL, 2);
INSERT INTO OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (107, 'Year of Identification', '2024-08-12 12:16:52', 83, null, 6, null, null, null);
INSERT INTO OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (108, 'Incorporation Date', '2024-08-12 12:16:52', 83, null, 6, null, null, null);
INSERT INTO OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (109, 'Investment Date', '2024-08-12 12:16:52', 83, null, 6, null, null, null);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (111, 'State', '2023-09-08 10:21:49.0', 89, 1, 1, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (112, 'Zip Code', '2023-09-08 10:21:49.0', 90, 1, 1, 'CONTACTS.ZIP_CODE', NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (113, 'Country/Region', '2023-09-08 10:21:49.0', 54, 1, 1, 'COMPANY.COUNTRY_REGION', NULL,
        2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (114, 'Financial Currency', '2023-09-08 10:21:49.0', 29, NULL, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (117, 'Date of entry into relationship', '2023-09-08 10:21:49.0', 83, 0, 6, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (119, 'Main Contacts', '2023-09-08 10:21:49.0', 92, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (120, 'Legal Form', '2023-09-08 10:21:49.0', 61, 1, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (121, 'Single or Multi country investment', '2023-09-08 10:21:49.0', 94, 0, NULL, NULL,
        'editDealCompanyOverview.singleCountryInvestment', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (122, 'Allocation Criteria', '2023-09-08 10:21:49.0', 95, 0, NULL, NULL,
        'editDealCompanyOverview.allocationCriteria', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (123, 'Shares', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (124, 'Preferred shares', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (125, 'Bonds', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (126, 'Shareholder''s loan', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (127, 'Repayable advance', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (128, 'Subsidy', '2023-09-08 10:21:49.0', NULL, NULL, 11, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (129, 'Fund Investment Size (In LCY)', '2023-09-08 10:21:49.0', 99, 0, 19,
        'EDIT_DEAL_COMPANY_OVERVIEW.FUND_INVESTMENT_SIZE_LCY', NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (130, 'Total Transaction Size (In LCY)', '2023-09-08 10:21:49.0', 98, 0, 19, NULL, NULL, 1);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (131, 'Outstanding Portfolio size if MFI in Lcy', '2023-09-08 10:21:49.0', 100, 0, 8, NULL,
        NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (132, 'FX rate used', '2023-09-08 10:21:49.0', 100, 0, 8, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (133, 'Valuation Method', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (134, 'Method detailed', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (135, 'Type of KPI', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (136, 'KPI baseline used for valuation (if applicable)', '2023-09-08 10:21:49.0', 101, 0, 10,
        NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (137, 'Entreprise value', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (138, 'FX rate used for valuation', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (139, 'Valuation / Revenue', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (140, 'Valuation / EBITDA', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (141, 'Valuation / Net Income', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (142, 'Valuation / Equity', '2023-09-08 10:21:49.0', 101, 0, 10, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (167, 'Is the deal eligible to another I&P vehicule or program?', '2023-09-08 10:21:49.0',
        102, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (170, 'Is the deal eligible for the program?', '2023-09-08 10:21:49.0', 102, 0, 12, NULL,
        NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (171, 'Score from the eligibility form', '2023-09-08 10:21:49.0', 102, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (172, 'If yes, specify and reason for allocation to the Fund/program in charge',
        '2023-09-08 10:21:49.0', 102, 0, 12, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (175, 'Sector', '2023-09-08 10:21:49.0', 110, 1, NULL, 'DEAL.SECTORS',
        'dealCompanyDashboard.dropDownSector', 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (187, 'Year', '2023-09-08 10:21:49.0', 66, 0, 8, NULL, 'editDealCompanyOverview.asOfYear',
        2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (188, 'Tags', '2023-09-08 10:21:49.0', 93, NULL, 0, NULL, NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (189, 'Phone', '2023-09-08 10:21:49.0', 111, NULL, 0, 'CONTACTS.PHONE', NULL, 2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (190, 'Exchange Rate', '2023-09-08 10:21:49.0', 112, NULL, NULL, 'DEAL.EXCHANGE_RATE', NULL,
        2);
INSERT INTO OverviewFields(id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                           relatedFieldSetEnum, labelKey, visibilityKey, overviewFieldType)
VALUES (191, 'Closing Date', '2023-09-08 10:21:49.0', 113, NULL, 6, 'COMPANY.CLOSING_DATE', NULL,
        2);


/*INSERT OverviewFieldsStatusConfiguration*/
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20870, 1, 0, 1, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20871, 1, 0, 1, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20872, 1, 0, 1, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20873, 1, 0, 2, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20874, 1, 0, 2, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20875, 1, 0, 2, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20876, 1, 0, 3, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20877, 1, 0, 3, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20878, 1, 0, 3, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20879, 1, 0, 4, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20880, 1, 0, 4, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20881, 1, 0, 4, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20882, 1, 0, 5, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20883, 1, 0, 5, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20884, 1, 0, 5, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20885, 1, 0, 6, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20886, 1, 0, 6, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20887, 1, 0, 6, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20888, 1, 0, 7, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20889, 1, 0, 7, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20890, 1, 0, 7, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20891, 1, 0, 8, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20892, 1, 0, 8, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20893, 1, 0, 8, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20894, 1, 0, 9, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20895, 1, 0, 9, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20896, 1, 0, 9, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20897, 1, 0, 10, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20898, 1, 0, 10, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20899, 1, 0, 10, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20900, 1, 0, 11, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20901, 1, 0, 11, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20902, 1, 0, 11, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20903, 1, 0, 12, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20904, 1, 0, 12, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20905, 1, 0, 12, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20906, 1, 0, 13, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20907, 1, 0, 13, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20908, 1, 0, 13, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20909, 1, 0, 14, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20910, 1, 0, 14, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20911, 1, 0, 14, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20912, 1, 0, 15, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20913, 1, 0, 15, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20914, 1, 0, 15, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20915, 1, 0, 16, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20916, 1, 0, 16, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20917, 1, 0, 16, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20918, 1, 0, 17, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20919, 1, 0, 17, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20920, 1, 0, 17, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20921, 1, 0, 18, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20922, 1, 0, 18, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20923, 1, 0, 18, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20924, 1, 0, 19, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20925, 1, 0, 19, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20926, 1, 0, 19, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20927, 1, 0, 20, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20928, 1, 0, 20, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20929, 1, 0, 20, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20930, 1, 0, 21, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20931, 1, 0, 21, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20932, 1, 0, 21, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20933, 1, 0, 22, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20934, 1, 0, 22, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20935, 1, 0, 22, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20936, 1, 0, 23, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20937, 1, 0, 23, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20938, 1, 0, 23, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20939, 1, 0, 25, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20940, 1, 0, 25, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20941, 1, 0, 25, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20942, 1, 0, 26, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20943, 1, 0, 26, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20944, 1, 0, 26, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20945, 1, 0, 27, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20946, 1, 0, 27, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20947, 1, 0, 27, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20948, 1, 0, 28, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20949, 1, 0, 28, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20950, 1, 0, 28, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20951, 1, 0, 109, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20952, 1, 0, 109, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20953, 1, 0, 109, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20954, 1, 0, 30, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20955, 1, 0, 30, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20956, 1, 0, 30, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20957, 1, 0, 31, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20958, 1, 0, 31, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20959, 1, 0, 31, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20960, 1, 0, 32, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20961, 1, 0, 32, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20962, 1, 0, 32, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20963, 1, 0, 33, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20964, 1, 0, 33, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20965, 1, 0, 33, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20966, 1, 0, 34, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20967, 1, 0, 34, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20968, 1, 0, 34, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20969, 1, 0, 35, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20970, 1, 0, 35, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20971, 1, 0, 35, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20972, 1, 0, 36, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20973, 1, 0, 36, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20974, 1, 0, 36, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20975, 1, 0, 37, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20976, 1, 0, 37, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20977, 1, 0, 37, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20978, 1, 0, 38, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20979, 1, 0, 38, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20980, 1, 0, 38, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20981, 1, 0, 39, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20982, 1, 0, 39, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20983, 1, 0, 39, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20984, 1, 0, 40, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20985, 1, 0, 40, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20986, 1, 0, 40, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20987, 1, 0, 41, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20988, 1, 0, 41, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20989, 1, 0, 41, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20990, 1, 0, 42, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20991, 1, 0, 42, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20992, 1, 0, 42, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20993, 1, 0, 43, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20994, 1, 0, 43, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20995, 1, 0, 43, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20996, 1, 0, 44, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20997, 1, 0, 44, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20998, 1, 0, 44, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (20999, 1, 0, 45, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21000, 1, 0, 45, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21001, 1, 0, 45, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21002, 1, 0, 46, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21003, 1, 0, 46, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21004, 1, 0, 46, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21005, 1, 0, 47, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21006, 1, 0, 47, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21007, 1, 0, 47, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21008, 1, 0, 48, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21009, 1, 0, 48, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21010, 1, 0, 48, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21011, 1, 0, 49, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21012, 1, 0, 49, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21013, 1, 0, 49, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21014, 1, 0, 50, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21015, 1, 0, 50, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21016, 1, 0, 50, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21017, 1, 0, 51, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21018, 1, 0, 51, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21019, 1, 0, 51, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21020, 1, 0, 53, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21021, 1, 0, 53, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21022, 1, 0, 53, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21023, 1, 0, 54, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21024, 1, 0, 54, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21025, 1, 0, 54, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21026, 1, 0, 55, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21027, 1, 0, 55, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21028, 1, 0, 55, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21029, 1, 0, 57, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21030, 1, 0, 57, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21031, 1, 0, 57, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21032, 1, 0, 59, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21033, 1, 0, 59, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21034, 1, 0, 59, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21035, 1, 0, 60, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21036, 1, 0, 60, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21037, 1, 0, 60, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21038, 1, 0, 61, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21039, 1, 0, 61, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21040, 1, 0, 61, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21041, 1, 0, 62, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21042, 1, 0, 62, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21043, 1, 0, 62, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21044, 1, 0, 63, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21045, 1, 0, 63, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21046, 1, 0, 63, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21047, 1, 0, 64, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21048, 1, 0, 64, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21049, 1, 0, 64, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21050, 1, 0, 65, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21051, 1, 0, 65, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21052, 1, 0, 65, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21053, 1, 0, 66, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21054, 1, 0, 66, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21055, 1, 0, 66, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21056, 1, 0, 67, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21057, 1, 0, 67, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21058, 1, 0, 67, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21059, 1, 0, 68, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21060, 1, 0, 68, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21061, 1, 0, 68, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21062, 1, 0, 69, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21063, 1, 0, 69, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21064, 1, 0, 69, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21065, 1, 0, 70, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21066, 1, 0, 70, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21067, 1, 0, 70, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21068, 1, 0, 71, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21069, 1, 0, 71, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21070, 1, 0, 71, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21071, 1, 0, 107, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21072, 1, 0, 107, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21073, 1, 0, 107, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21074, 1, 0, 108, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21075, 1, 0, 108, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21076, 1, 0, 108, 143);



INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21080, 1, 0, 77, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21081, 1, 0, 77, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21082, 1, 0, 77, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21083, 1, 0, 78, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21084, 1, 0, 78, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21085, 1, 0, 78, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21086, 1, 0, 79, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21087, 1, 0, 79, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21088, 1, 0, 79, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21089, 1, 0, 81, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21090, 1, 0, 81, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21091, 1, 0, 81, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21092, 1, 0, 83, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21093, 1, 0, 83, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21094, 1, 0, 83, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21095, 1, 0, 85, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21096, 1, 0, 85, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21097, 1, 0, 85, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21098, 1, 0, 86, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21099, 1, 0, 86, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21100, 1, 0, 86, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21101, 1, 0, 87, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21102, 1, 0, 87, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21103, 1, 0, 87, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21104, 1, 0, 89, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21105, 1, 0, 89, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21106, 1, 0, 89, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21107, 1, 0, 90, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21108, 1, 0, 90, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21109, 1, 0, 90, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21110, 1, 0, 91, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21111, 1, 0, 91, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21112, 1, 0, 91, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21113, 1, 0, 92, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21114, 1, 0, 92, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21115, 1, 0, 92, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21116, 1, 0, 93, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21117, 1, 0, 93, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21118, 1, 0, 93, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21119, 1, 0, 94, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21120, 1, 0, 94, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21121, 1, 0, 94, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21122, 1, 0, 96, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21123, 1, 0, 96, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21124, 1, 0, 96, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21125, 1, 0, 97, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21126, 1, 0, 97, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21127, 1, 0, 97, 143);



INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21137, 1, 0, 110, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21138, 1, 0, 110, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21139, 1, 0, 110, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21140, 1, 0, 111, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21141, 1, 0, 111, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21142, 1, 0, 111, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21143, 1, 0, 112, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21144, 1, 0, 112, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21145, 1, 0, 112, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21146, 1, 0, 113, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21147, 1, 0, 113, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21148, 1, 0, 113, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21149, 1, 0, 114, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21150, 1, 0, 114, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21151, 1, 0, 114, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21152, 1, 0, 117, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21153, 1, 0, 117, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21154, 1, 0, 117, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21158, 1, 0, 119, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21159, 1, 0, 119, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21160, 1, 0, 119, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21161, 1, 0, 120, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21162, 1, 0, 120, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21163, 1, 0, 120, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21164, 1, 0, 121, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21165, 1, 0, 121, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21166, 1, 0, 121, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21167, 1, 0, 122, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21168, 1, 0, 122, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21169, 1, 0, 122, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21170, 1, 0, 123, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21171, 1, 0, 123, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21172, 1, 0, 123, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21173, 1, 0, 124, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21174, 1, 0, 124, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21175, 1, 0, 124, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21176, 1, 0, 125, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21177, 1, 0, 125, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21178, 1, 0, 125, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21179, 1, 0, 126, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21180, 1, 0, 126, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21181, 1, 0, 126, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21182, 1, 0, 127, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21183, 1, 0, 127, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21184, 1, 0, 127, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21185, 1, 0, 128, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21186, 1, 0, 128, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21187, 1, 0, 128, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21188, 1, 0, 129, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21189, 1, 0, 129, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21190, 1, 0, 129, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21191, 1, 0, 130, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21192, 1, 0, 130, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21193, 1, 0, 130, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21194, 1, 0, 131, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21195, 1, 0, 131, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21196, 1, 0, 131, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21197, 1, 0, 132, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21198, 1, 0, 132, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21199, 1, 0, 132, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21200, 1, 0, 133, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21201, 1, 0, 133, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21202, 1, 0, 133, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21203, 1, 0, 134, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21204, 1, 0, 134, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21205, 1, 0, 134, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21206, 1, 0, 135, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21207, 1, 0, 135, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21208, 1, 0, 135, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21209, 1, 0, 136, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21210, 1, 0, 136, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21211, 1, 0, 136, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21212, 1, 0, 137, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21213, 1, 0, 137, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21214, 1, 0, 137, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21215, 1, 0, 138, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21216, 1, 0, 138, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21217, 1, 0, 138, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21218, 1, 0, 139, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21219, 1, 0, 139, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21220, 1, 0, 139, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21221, 1, 0, 140, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21222, 1, 0, 140, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21223, 1, 0, 140, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21224, 1, 0, 141, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21225, 1, 0, 141, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21226, 1, 0, 141, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21227, 1, 0, 142, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21228, 1, 0, 142, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21229, 1, 0, 142, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21230, 1, 0, 167, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21231, 1, 0, 167, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21232, 1, 0, 167, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21233, 1, 0, 170, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21234, 1, 0, 170, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21235, 1, 0, 170, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21236, 1, 0, 171, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21237, 1, 0, 171, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21238, 1, 0, 171, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21239, 1, 0, 172, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21240, 1, 0, 172, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21241, 1, 0, 172, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21242, 1, 0, 175, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21243, 1, 0, 175, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21244, 1, 0, 175, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21245, 1, 0, 187, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21246, 1, 0, 187, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21247, 1, 0, 187, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21248, 1, 0, 188, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21249, 1, 0, 188, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21250, 1, 0, 188, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21251, 1, 0, 189, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21252, 1, 0, 189, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21253, 1, 0, 189, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21254, 1, 0, 190, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21255, 1, 0, 190, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21256, 1, 0, 190, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21257, 1, 0, 191, 141);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21258, 1, 0, 191, 142);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21259, 1, 0, 191, 143);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21263, 1, 0, 1, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21264, 1, 0, 1, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21265, 1, 0, 1, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21266, 1, 0, 1, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21267, 1, 0, 1, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21268, 1, 0, 1, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21269, 1, 0, 1, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21270, 1, 0, 2, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21271, 1, 0, 2, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21272, 1, 0, 2, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21273, 1, 0, 2, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21274, 1, 0, 2, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21275, 1, 0, 2, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21276, 1, 0, 2, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21277, 1, 0, 3, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21278, 1, 0, 3, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21279, 1, 0, 3, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21280, 1, 0, 3, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21281, 1, 0, 3, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21282, 1, 0, 3, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21283, 1, 0, 3, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21284, 1, 0, 4, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21285, 1, 0, 4, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21286, 1, 0, 4, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21287, 1, 0, 4, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21288, 1, 0, 4, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21289, 1, 0, 4, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21290, 1, 0, 4, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21291, 1, 0, 5, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21292, 1, 0, 5, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21293, 1, 0, 5, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21294, 1, 0, 5, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21295, 1, 0, 5, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21296, 1, 0, 5, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21297, 1, 0, 5, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21298, 1, 0, 6, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21299, 1, 0, 6, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21300, 1, 0, 6, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21301, 1, 0, 6, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21302, 1, 0, 6, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21303, 1, 0, 6, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21304, 1, 0, 6, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21305, 1, 0, 7, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21306, 1, 0, 7, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21307, 1, 0, 7, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21308, 1, 0, 7, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21309, 1, 0, 7, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21310, 1, 0, 7, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21311, 1, 0, 7, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21312, 1, 0, 8, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21313, 1, 0, 8, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21314, 1, 0, 8, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21315, 1, 0, 8, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21316, 1, 0, 8, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21317, 1, 0, 8, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21318, 1, 0, 8, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21319, 1, 0, 9, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21320, 1, 0, 9, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21321, 1, 0, 9, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21322, 1, 0, 9, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21323, 1, 0, 9, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21324, 1, 0, 9, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21325, 1, 0, 9, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21326, 1, 0, 10, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21327, 1, 0, 10, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21328, 1, 0, 10, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21329, 1, 0, 10, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21330, 1, 0, 10, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21331, 1, 0, 10, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21332, 1, 0, 10, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21333, 1, 0, 11, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21334, 1, 0, 11, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21335, 1, 0, 11, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21336, 1, 0, 11, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21337, 1, 0, 11, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21338, 1, 0, 11, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21339, 1, 0, 11, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21340, 1, 0, 12, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21341, 1, 0, 12, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21342, 1, 0, 12, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21343, 1, 0, 12, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21344, 1, 0, 12, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21345, 1, 0, 12, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21346, 1, 0, 12, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21347, 1, 0, 13, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21348, 1, 0, 13, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21349, 1, 0, 13, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21350, 1, 0, 13, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21351, 1, 0, 13, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21352, 1, 0, 13, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21353, 1, 0, 13, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21354, 1, 0, 14, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21355, 1, 0, 14, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21356, 1, 0, 14, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21357, 1, 0, 14, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21358, 1, 0, 14, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21359, 1, 0, 14, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21360, 1, 0, 14, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21361, 1, 0, 15, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21362, 1, 0, 15, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21363, 1, 0, 15, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21364, 1, 0, 15, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21365, 1, 0, 15, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21366, 1, 0, 15, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21367, 1, 0, 15, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21368, 1, 0, 16, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21369, 1, 0, 16, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21370, 1, 0, 16, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21371, 1, 0, 16, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21372, 1, 0, 16, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21373, 1, 0, 16, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21374, 1, 0, 16, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21375, 1, 0, 17, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21376, 1, 0, 17, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21377, 1, 0, 17, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21378, 1, 0, 17, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21379, 1, 0, 17, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21380, 1, 0, 17, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21381, 1, 0, 17, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21382, 1, 0, 18, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21383, 1, 0, 18, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21384, 1, 0, 18, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21385, 1, 0, 18, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21386, 1, 0, 18, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21387, 1, 0, 18, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21388, 1, 0, 18, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21389, 1, 0, 19, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21390, 1, 0, 19, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21391, 1, 0, 19, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21392, 1, 0, 19, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21393, 1, 0, 19, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21394, 1, 0, 19, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21395, 1, 0, 19, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21396, 1, 0, 20, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21397, 1, 0, 20, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21398, 1, 0, 20, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21399, 1, 0, 20, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21400, 1, 0, 20, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21401, 1, 0, 20, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21402, 1, 0, 20, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21403, 1, 0, 21, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21404, 1, 0, 21, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21405, 1, 0, 21, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21406, 1, 0, 21, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21407, 1, 0, 21, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21408, 1, 0, 21, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21409, 1, 0, 21, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21410, 1, 0, 22, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21411, 1, 0, 22, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21412, 1, 0, 22, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21413, 1, 0, 22, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21414, 1, 0, 22, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21415, 1, 0, 22, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21416, 1, 0, 22, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21417, 1, 0, 23, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21418, 1, 0, 23, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21419, 1, 0, 23, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21420, 1, 0, 23, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21421, 1, 0, 23, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21422, 1, 0, 23, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21423, 1, 0, 23, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21424, 1, 0, 25, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21425, 1, 0, 25, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21426, 1, 0, 25, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21427, 1, 0, 25, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21428, 1, 0, 25, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21429, 1, 0, 25, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21430, 1, 0, 25, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21431, 1, 0, 26, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21432, 1, 0, 26, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21433, 1, 0, 26, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21434, 1, 0, 26, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21435, 1, 0, 26, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21436, 1, 0, 26, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21437, 1, 0, 26, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21438, 1, 0, 27, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21439, 1, 0, 27, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21440, 1, 0, 27, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21441, 1, 0, 27, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21442, 1, 0, 27, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21443, 1, 0, 27, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21444, 1, 0, 27, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21445, 1, 0, 28, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21446, 1, 0, 28, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21447, 1, 0, 28, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21448, 1, 0, 28, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21449, 1, 0, 28, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21450, 1, 0, 28, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21451, 1, 0, 28, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21452, 1, 0, 109, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21453, 1, 0, 109, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21454, 1, 0, 109, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21455, 1, 0, 109, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21456, 1, 0, 109, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21457, 1, 0, 109, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21458, 1, 0, 109, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21459, 1, 0, 30, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21460, 1, 0, 30, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21461, 1, 0, 30, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21462, 1, 0, 30, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21463, 1, 0, 30, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21464, 1, 0, 30, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21465, 1, 0, 30, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21466, 1, 0, 31, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21467, 1, 0, 31, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21468, 1, 0, 31, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21469, 1, 0, 31, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21470, 1, 0, 31, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21471, 1, 0, 31, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21472, 1, 0, 31, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21473, 1, 0, 32, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21474, 1, 0, 32, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21475, 1, 0, 32, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21476, 1, 0, 32, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21477, 1, 0, 32, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21478, 1, 0, 32, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21479, 1, 0, 32, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21480, 1, 0, 33, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21481, 1, 0, 33, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21482, 1, 0, 33, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21483, 1, 0, 33, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21484, 1, 0, 33, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21485, 1, 0, 33, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21486, 1, 0, 33, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21487, 1, 0, 34, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21488, 1, 0, 34, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21489, 1, 0, 34, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21490, 1, 0, 34, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21491, 1, 0, 34, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21492, 1, 0, 34, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21493, 1, 0, 34, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21494, 1, 0, 35, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21495, 1, 0, 35, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21496, 1, 0, 35, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21497, 1, 0, 35, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21498, 1, 0, 35, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21499, 1, 0, 35, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21500, 1, 0, 35, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21501, 1, 0, 36, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21502, 1, 0, 36, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21503, 1, 0, 36, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21504, 1, 0, 36, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21505, 1, 0, 36, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21506, 1, 0, 36, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21507, 1, 0, 36, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21508, 1, 0, 37, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21509, 1, 0, 37, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21510, 1, 0, 37, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21511, 1, 0, 37, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21512, 1, 0, 37, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21513, 1, 0, 37, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21514, 1, 0, 37, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21515, 1, 0, 38, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21516, 1, 0, 38, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21517, 1, 0, 38, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21518, 1, 0, 38, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21519, 1, 0, 38, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21520, 1, 0, 38, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21521, 1, 0, 38, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21522, 1, 0, 39, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21523, 1, 0, 39, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21524, 1, 0, 39, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21525, 1, 0, 39, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21526, 1, 0, 39, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21527, 1, 0, 39, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21528, 1, 0, 39, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21529, 1, 0, 40, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21530, 1, 0, 40, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21531, 1, 0, 40, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21532, 1, 0, 40, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21533, 1, 0, 40, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21534, 1, 0, 40, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21535, 1, 0, 40, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21536, 1, 0, 41, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21537, 1, 0, 41, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21538, 1, 0, 41, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21539, 1, 0, 41, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21540, 1, 0, 41, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21541, 1, 0, 41, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21542, 1, 0, 41, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21543, 1, 0, 42, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21544, 1, 0, 42, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21545, 1, 0, 42, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21546, 1, 0, 42, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21547, 1, 0, 42, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21548, 1, 0, 42, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21549, 1, 0, 42, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21550, 1, 0, 43, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21551, 1, 0, 43, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21552, 1, 0, 43, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21553, 1, 0, 43, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21554, 1, 0, 43, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21555, 1, 0, 43, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21556, 1, 0, 43, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21557, 1, 0, 44, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21558, 1, 0, 44, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21559, 1, 0, 44, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21560, 1, 0, 44, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21561, 1, 0, 44, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21562, 1, 0, 44, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21563, 1, 0, 44, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21564, 1, 0, 45, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21565, 1, 0, 45, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21566, 1, 0, 45, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21567, 1, 0, 45, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21568, 1, 0, 45, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21569, 1, 0, 45, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21570, 1, 0, 45, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21571, 1, 0, 46, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21572, 1, 0, 46, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21573, 1, 0, 46, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21574, 1, 0, 46, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21575, 1, 0, 46, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21576, 1, 0, 46, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21577, 1, 0, 46, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21578, 1, 0, 47, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21579, 1, 0, 47, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21580, 1, 0, 47, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21581, 1, 0, 47, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21582, 1, 0, 47, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21583, 1, 0, 47, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21584, 1, 0, 47, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21585, 1, 0, 48, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21586, 1, 0, 48, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21587, 1, 0, 48, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21588, 1, 0, 48, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21589, 1, 0, 48, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21590, 1, 0, 48, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21591, 1, 0, 48, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21592, 1, 0, 49, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21593, 1, 0, 49, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21594, 1, 0, 49, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21595, 1, 0, 49, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21596, 1, 0, 49, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21597, 1, 0, 49, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21598, 1, 0, 49, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21599, 1, 0, 50, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21600, 1, 0, 50, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21601, 1, 0, 50, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21602, 1, 0, 50, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21603, 1, 0, 50, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21604, 1, 0, 50, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21605, 1, 0, 50, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21606, 1, 0, 51, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21607, 1, 0, 51, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21608, 1, 0, 51, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21609, 1, 0, 51, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21610, 1, 0, 51, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21611, 1, 0, 51, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21612, 1, 0, 51, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21613, 1, 0, 53, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21614, 1, 0, 53, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21615, 1, 0, 53, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21616, 1, 0, 53, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21617, 1, 0, 53, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21618, 1, 0, 53, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21619, 1, 0, 53, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21620, 1, 0, 54, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21621, 1, 0, 54, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21622, 1, 0, 54, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21623, 1, 0, 54, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21624, 1, 0, 54, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21625, 1, 0, 54, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21626, 1, 0, 54, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21627, 1, 0, 55, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21628, 1, 0, 55, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21629, 1, 0, 55, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21630, 1, 0, 55, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21631, 1, 0, 55, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21632, 1, 0, 55, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21633, 1, 0, 55, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21634, 1, 0, 57, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21635, 1, 0, 57, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21636, 1, 0, 57, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21637, 1, 0, 57, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21638, 1, 0, 57, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21639, 1, 0, 57, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21640, 1, 0, 57, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21641, 1, 0, 59, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21642, 1, 0, 59, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21643, 1, 0, 59, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21644, 1, 0, 59, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21645, 1, 0, 59, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21646, 1, 0, 59, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21647, 1, 0, 59, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21648, 1, 0, 60, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21649, 1, 0, 60, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21650, 1, 0, 60, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21651, 1, 0, 60, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21652, 1, 0, 60, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21653, 1, 0, 60, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21654, 1, 0, 60, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21655, 1, 0, 61, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21656, 1, 0, 61, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21657, 1, 0, 61, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21658, 1, 0, 61, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21659, 1, 0, 61, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21660, 1, 0, 61, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21661, 1, 0, 61, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21662, 1, 0, 62, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21663, 1, 0, 62, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21664, 1, 0, 62, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21665, 1, 0, 62, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21666, 1, 0, 62, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21667, 1, 0, 62, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21668, 1, 0, 62, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21669, 1, 0, 63, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21670, 1, 0, 63, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21671, 1, 0, 63, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21672, 1, 0, 63, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21673, 1, 0, 63, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21674, 1, 0, 63, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21675, 1, 0, 63, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21676, 1, 0, 64, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21677, 1, 0, 64, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21678, 1, 0, 64, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21679, 1, 0, 64, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21680, 1, 0, 64, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21681, 1, 0, 64, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21682, 1, 0, 64, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21683, 1, 0, 65, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21684, 1, 0, 65, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21685, 1, 0, 65, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21686, 1, 0, 65, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21687, 1, 0, 65, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21688, 1, 0, 65, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21689, 1, 0, 65, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21690, 1, 0, 66, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21691, 1, 0, 66, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21692, 1, 0, 66, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21693, 1, 0, 66, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21694, 1, 0, 66, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21695, 1, 0, 66, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21696, 1, 0, 66, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21697, 1, 0, 67, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21698, 1, 0, 67, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21699, 1, 0, 67, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21700, 1, 0, 67, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21701, 1, 0, 67, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21702, 1, 0, 67, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21703, 1, 0, 67, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21704, 1, 0, 68, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21705, 1, 0, 68, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21706, 1, 0, 68, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21707, 1, 0, 68, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21708, 1, 0, 68, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21709, 1, 0, 68, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21710, 1, 0, 68, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21711, 1, 0, 69, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21712, 1, 0, 69, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21713, 1, 0, 69, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21714, 1, 0, 69, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21715, 1, 0, 69, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21716, 1, 0, 69, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21717, 1, 0, 69, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21718, 1, 0, 70, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21719, 1, 0, 70, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21720, 1, 0, 70, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21721, 1, 0, 70, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21722, 1, 0, 70, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21723, 1, 0, 70, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21724, 1, 0, 70, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21725, 1, 0, 71, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21726, 1, 0, 71, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21727, 1, 0, 71, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21728, 1, 0, 71, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21729, 1, 0, 71, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21730, 1, 0, 71, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21731, 1, 0, 71, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21732, 1, 0, 107, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21733, 1, 0, 107, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21734, 1, 0, 107, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21735, 1, 0, 107, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21736, 1, 0, 107, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21737, 1, 0, 107, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21738, 1, 0, 107, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21739, 1, 0, 108, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21740, 1, 0, 108, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21741, 1, 0, 108, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21742, 1, 0, 108, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21743, 1, 0, 108, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21744, 1, 0, 108, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21745, 1, 0, 108, 150);



INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21753, 1, 0, 77, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21754, 1, 0, 77, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21755, 1, 0, 77, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21756, 1, 0, 77, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21757, 1, 0, 77, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21758, 1, 0, 77, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21759, 1, 0, 77, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21760, 1, 0, 78, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21761, 1, 0, 78, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21762, 1, 0, 78, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21763, 1, 0, 78, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21764, 1, 0, 78, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21765, 1, 0, 78, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21766, 1, 0, 78, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21767, 1, 0, 79, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21768, 1, 0, 79, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21769, 1, 0, 79, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21770, 1, 0, 79, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21771, 1, 0, 79, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21772, 1, 0, 79, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21773, 1, 0, 79, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21774, 1, 0, 81, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21775, 1, 0, 81, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21776, 1, 0, 81, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21777, 1, 0, 81, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21778, 1, 0, 81, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21779, 1, 0, 81, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21780, 1, 0, 81, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21781, 1, 0, 83, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21782, 1, 0, 83, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21783, 1, 0, 83, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21784, 1, 0, 83, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21785, 1, 0, 83, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21786, 1, 0, 83, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21787, 1, 0, 83, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21788, 1, 0, 85, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21789, 1, 0, 85, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21790, 1, 0, 85, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21791, 1, 0, 85, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21792, 1, 0, 85, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21793, 1, 0, 85, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21794, 1, 0, 85, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21795, 1, 0, 86, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21796, 1, 0, 86, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21797, 1, 0, 86, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21798, 1, 0, 86, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21799, 1, 0, 86, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21800, 1, 0, 86, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21801, 1, 0, 86, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21802, 1, 0, 87, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21803, 1, 0, 87, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21804, 1, 0, 87, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21805, 1, 0, 87, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21806, 1, 0, 87, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21807, 1, 0, 87, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21808, 1, 0, 87, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21809, 1, 0, 89, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21810, 1, 0, 89, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21811, 1, 0, 89, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21812, 1, 0, 89, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21813, 1, 0, 89, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21814, 1, 0, 89, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21815, 1, 0, 89, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21816, 1, 0, 90, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21817, 1, 0, 90, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21818, 1, 0, 90, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21819, 1, 0, 90, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21820, 1, 0, 90, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21821, 1, 0, 90, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21822, 1, 0, 90, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21823, 1, 0, 91, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21824, 1, 0, 91, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21825, 1, 0, 91, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21826, 1, 0, 91, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21827, 1, 0, 91, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21828, 1, 0, 91, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21829, 1, 0, 91, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21830, 1, 0, 92, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21831, 1, 0, 92, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21832, 1, 0, 92, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21833, 1, 0, 92, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21834, 1, 0, 92, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21835, 1, 0, 92, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21836, 1, 0, 92, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21837, 1, 0, 93, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21838, 1, 0, 93, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21839, 1, 0, 93, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21840, 1, 0, 93, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21841, 1, 0, 93, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21842, 1, 0, 93, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21843, 1, 0, 93, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21844, 1, 0, 94, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21845, 1, 0, 94, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21846, 1, 0, 94, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21847, 1, 0, 94, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21848, 1, 0, 94, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21849, 1, 0, 94, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21850, 1, 0, 94, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21851, 1, 0, 96, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21852, 1, 0, 96, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21853, 1, 0, 96, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21854, 1, 0, 96, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21855, 1, 0, 96, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21856, 1, 0, 96, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21857, 1, 0, 96, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21858, 1, 0, 97, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21859, 1, 0, 97, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21860, 1, 0, 97, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21861, 1, 0, 97, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21862, 1, 0, 97, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21863, 1, 0, 97, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21864, 1, 0, 97, 150);



INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21886, 1, 0, 110, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21887, 1, 0, 110, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21888, 1, 0, 110, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21889, 1, 0, 110, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21890, 1, 0, 110, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21891, 1, 0, 110, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21892, 1, 0, 110, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21893, 1, 0, 111, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21894, 1, 0, 111, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21895, 1, 0, 111, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21896, 1, 0, 111, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21897, 1, 0, 111, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21898, 1, 0, 111, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21899, 1, 0, 111, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21900, 1, 0, 112, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21901, 1, 0, 112, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21902, 1, 0, 112, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21903, 1, 0, 112, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21904, 1, 0, 112, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21905, 1, 0, 112, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21906, 1, 0, 112, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21907, 1, 0, 113, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21908, 1, 0, 113, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21909, 1, 0, 113, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21910, 1, 0, 113, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21911, 1, 0, 113, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21912, 1, 0, 113, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21913, 1, 0, 113, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21914, 1, 0, 114, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21915, 1, 0, 114, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21916, 1, 0, 114, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21917, 1, 0, 114, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21918, 1, 0, 114, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21919, 1, 0, 114, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21920, 1, 0, 114, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21921, 1, 0, 117, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21922, 1, 0, 117, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21923, 1, 0, 117, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21924, 1, 0, 117, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21925, 1, 0, 117, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21926, 1, 0, 117, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21927, 1, 0, 117, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21935, 1, 0, 119, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21936, 1, 0, 119, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21937, 1, 0, 119, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21938, 1, 0, 119, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21939, 1, 0, 119, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21940, 1, 0, 119, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21941, 1, 0, 119, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21942, 1, 0, 120, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21943, 1, 0, 120, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21944, 1, 0, 120, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21945, 1, 0, 120, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21946, 1, 0, 120, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21947, 1, 0, 120, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21948, 1, 0, 120, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21949, 1, 0, 121, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21950, 1, 0, 121, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21951, 1, 0, 121, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21952, 1, 0, 121, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21953, 1, 0, 121, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21954, 1, 0, 121, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21955, 1, 0, 121, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21956, 1, 0, 122, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21957, 1, 0, 122, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21958, 1, 0, 122, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21959, 1, 0, 122, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21960, 1, 0, 122, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21961, 1, 0, 122, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21962, 1, 0, 122, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21963, 1, 0, 123, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21964, 1, 0, 123, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21965, 1, 0, 123, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21966, 1, 0, 123, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21967, 1, 0, 123, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21968, 1, 0, 123, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21969, 1, 0, 123, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21970, 1, 0, 124, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21971, 1, 0, 124, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21972, 1, 0, 124, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21973, 1, 0, 124, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21974, 1, 0, 124, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21975, 1, 0, 124, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21976, 1, 0, 124, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21977, 1, 0, 125, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21978, 1, 0, 125, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21979, 1, 0, 125, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21980, 1, 0, 125, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21981, 1, 0, 125, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21982, 1, 0, 125, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21983, 1, 0, 125, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21984, 1, 0, 126, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21985, 1, 0, 126, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21986, 1, 0, 126, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21987, 1, 0, 126, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21988, 1, 0, 126, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21989, 1, 0, 126, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21990, 1, 0, 126, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21991, 1, 0, 127, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21992, 1, 0, 127, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21993, 1, 0, 127, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21994, 1, 0, 127, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21995, 1, 0, 127, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21996, 1, 0, 127, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21997, 1, 0, 127, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21998, 1, 0, 128, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (21999, 1, 0, 128, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22000, 1, 0, 128, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22001, 1, 0, 128, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22002, 1, 0, 128, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22003, 1, 0, 128, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22004, 1, 0, 128, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22005, 1, 0, 129, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22006, 1, 0, 129, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22007, 1, 0, 129, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22008, 1, 0, 129, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22009, 1, 0, 129, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22010, 1, 0, 129, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22011, 1, 0, 129, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22012, 1, 0, 130, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22013, 1, 0, 130, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22014, 1, 0, 130, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22015, 1, 0, 130, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22016, 1, 0, 130, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22017, 1, 0, 130, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22018, 1, 0, 130, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22019, 1, 0, 131, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22020, 1, 0, 131, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22021, 1, 0, 131, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22022, 1, 0, 131, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22023, 1, 0, 131, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22024, 1, 0, 131, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22025, 1, 0, 131, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22026, 1, 0, 132, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22027, 1, 0, 132, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22028, 1, 0, 132, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22029, 1, 0, 132, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22030, 1, 0, 132, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22031, 1, 0, 132, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22032, 1, 0, 132, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22033, 1, 0, 133, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22034, 1, 0, 133, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22035, 1, 0, 133, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22036, 1, 0, 133, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22037, 1, 0, 133, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22038, 1, 0, 133, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22039, 1, 0, 133, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22040, 1, 0, 134, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22041, 1, 0, 134, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22042, 1, 0, 134, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22043, 1, 0, 134, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22044, 1, 0, 134, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22045, 1, 0, 134, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22046, 1, 0, 134, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22047, 1, 0, 135, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22048, 1, 0, 135, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22049, 1, 0, 135, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22050, 1, 0, 135, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22051, 1, 0, 135, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22052, 1, 0, 135, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22053, 1, 0, 135, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22054, 1, 0, 136, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22055, 1, 0, 136, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22056, 1, 0, 136, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22057, 1, 0, 136, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22058, 1, 0, 136, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22059, 1, 0, 136, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22060, 1, 0, 136, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22061, 1, 0, 137, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22062, 1, 0, 137, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22063, 1, 0, 137, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22064, 1, 0, 137, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22065, 1, 0, 137, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22066, 1, 0, 137, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22067, 1, 0, 137, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22068, 1, 0, 138, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22069, 1, 0, 138, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22070, 1, 0, 138, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22071, 1, 0, 138, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22072, 1, 0, 138, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22073, 1, 0, 138, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22074, 1, 0, 138, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22075, 1, 0, 139, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22076, 1, 0, 139, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22077, 1, 0, 139, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22078, 1, 0, 139, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22079, 1, 0, 139, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22080, 1, 0, 139, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22081, 1, 0, 139, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22082, 1, 0, 140, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22083, 1, 0, 140, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22084, 1, 0, 140, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22085, 1, 0, 140, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22086, 1, 0, 140, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22087, 1, 0, 140, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22088, 1, 0, 140, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22089, 1, 0, 141, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22090, 1, 0, 141, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22091, 1, 0, 141, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22092, 1, 0, 141, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22093, 1, 0, 141, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22094, 1, 0, 141, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22095, 1, 0, 141, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22096, 1, 0, 142, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22097, 1, 0, 142, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22098, 1, 0, 142, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22099, 1, 0, 142, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22100, 1, 0, 142, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22101, 1, 0, 142, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22102, 1, 0, 142, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22103, 1, 0, 167, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22104, 1, 0, 167, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22105, 1, 0, 167, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22106, 1, 0, 167, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22107, 1, 0, 167, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22108, 1, 0, 167, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22109, 1, 0, 167, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22110, 1, 0, 170, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22111, 1, 0, 170, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22112, 1, 0, 170, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22113, 1, 0, 170, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22114, 1, 0, 170, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22115, 1, 0, 170, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22116, 1, 0, 170, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22117, 1, 0, 171, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22118, 1, 0, 171, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22119, 1, 0, 171, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22120, 1, 0, 171, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22121, 1, 0, 171, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22122, 1, 0, 171, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22123, 1, 0, 171, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22124, 1, 0, 172, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22125, 1, 0, 172, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22126, 1, 0, 172, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22127, 1, 0, 172, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22128, 1, 0, 172, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22129, 1, 0, 172, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22130, 1, 0, 172, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22131, 1, 0, 175, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22132, 1, 0, 175, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22133, 1, 0, 175, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22134, 1, 0, 175, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22135, 1, 0, 175, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22136, 1, 0, 175, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22137, 1, 0, 175, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22138, 1, 0, 187, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22139, 1, 0, 187, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22140, 1, 0, 187, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22141, 1, 0, 187, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22142, 1, 0, 187, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22143, 1, 0, 187, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22144, 1, 0, 187, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22145, 1, 0, 188, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22146, 1, 0, 188, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22147, 1, 0, 188, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22148, 1, 0, 188, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22149, 1, 0, 188, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22150, 1, 0, 188, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22151, 1, 0, 188, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22152, 1, 0, 189, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22153, 1, 0, 189, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22154, 1, 0, 189, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22155, 1, 0, 189, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22156, 1, 0, 189, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22157, 1, 0, 189, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22158, 1, 0, 189, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22159, 1, 0, 190, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22160, 1, 0, 190, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22161, 1, 0, 190, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22162, 1, 0, 190, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22163, 1, 0, 190, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22164, 1, 0, 190, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22165, 1, 0, 190, 150);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22166, 1, 0, 191, 144);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22167, 1, 0, 191, 145);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22168, 1, 0, 191, 146);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22169, 1, 0, 191, 147);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22170, 1, 0, 191, 148);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22171, 1, 0, 191, 149);
INSERT INTO OverviewFieldsStatusConfiguration
    (id, displayed, mandatory, associatedField_id, status_id)
VALUES (22172, 1, 0, 191, 150);



