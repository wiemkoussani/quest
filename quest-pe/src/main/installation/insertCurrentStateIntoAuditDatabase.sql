--     TO BE EXECUTED ON THE MAIN DATABASE

update  deal set auditField=false where true;
update  contact set auditRelated=false where true;
update  company set auditField=false where true;
update  investor set auditField=false where true;
update  fund set auditField=false where true;
update  fund_raising set AuditRelated=false where true;
update  process_definition set auditField=false where true;
update  committee_meeting set auditField=false where true;
update  workflow_definition set auditField=false where true;
update  module set auditField=false where true;
update  sharing_rule set auditField=false where true;

--     FIRST SECTION END

delete from REVINFO where true;

insert into REVINFO(id,timestamp, user_id) VALUE (1,UNIX_TIMESTAMP(NOW(3))*1000,1);

insert into auditTest.ACCESS_CONFIGURATION_BLACK_LIST_USERS_AUD(rev,revtype, config_id, user_id)
select (select max(id)  from REVINFO) AS REV,0,config_id, user_id
from ACCESS_CONFIGURATION_BLACK_LIST_USERS;

INSERT INTO auditTest.ACCESS_CONFIGURATION_ROLES_AUD(REV,REVTYPE, CONFIG_ID, ROLE_ID)
SELECT  (select max(id)  from REVINFO) AS REV,0,config_id, role_id
from ACCESS_CONFIGURATION_ROLES;

insert into auditTest.ACCESS_CONFIGURATION_WHITE_LIST_USERS_AUD(rev,revtype, config_id, user_id )
select (select max(id)  from REVINFO) AS REV,0,config_id, user_id
from ACCESS_CONFIGURATION_BLACK_LIST_USERS;

insert into auditTest.ACCESS_RIGHT_REFERRED_USERS_AUD (REV, REVTYPE,access_right_id, referred_user_id)
select (select max(id) from REVINFO) as REV,0, access_right_id, referred_user_id
from ACCESS_RIGHT_REFERRED_USERS;

INSERT INTO auditTest.ACTIVITIES_RELATEDTO_AUD(REV, REVTYPE, ACTIVITY_ID, AFRICINVESTENTITYSUMMARY_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, ACTIVITY_ID, AFRICINVESTENTITYSUMMARY_ID
FROM ACTIVITIES_RELATEDTO;

insert into auditTest.ALERT_RELATEDTO_AUD(REV, REVTYPE, ALERT_ID, RELATEDTO_ID)
select  (select max(id)  from REVINFO) AS REV,0,ALERT_ID,RELATEDTO_ID
from ALERT_RELATEDTO;

INSERT INTO auditTest.action_follow_up_AUD(id, REV, REVTYPE, action, comment, initialDeadline, reminderBefore, status, updatedDeadline, committeeFollowUp_id, committeeTopic_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,action, comment, initialDeadline, reminderBefore, status, updatedDeadline, committeeFollowUp_id, committeeTopic_id
FROM  action_follow_up;

insert into auditTest.action_plan_category_parameter_AUD(id, REV, REVTYPE, active,sortRank,type,value,actionPlanCategoryEnum)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE, active,sortRank,type,value,actionPlanCategoryEnum
from  action_plan_category_parameter;

INSERT into auditTest.action_AUD(id, REV, REVTYPE, actionDate, comment, note, progress, company_id, fundRaising_id)
SELECT id, (select max(id) from REVINFO) as REV,0,actionDate, comment, note, progress, company_id, fundRaising_id
from  action;

INSERT Into auditTest.activity_AUD (id, REV, REVTYPE, creationDate, introducedDate, subject, company_id, type_id, disabled, notes, fundRaising,
                                     introducer_id, sendInvitation)
select id,(select max(id)  from REVINFO) AS REV,0,creationDate, introducedDate, subject, company_id, type_id, disabled, notes, fundRaising,
       introducer_id, sendInvitation
FROM  activity;

INSERT INTO auditTest.activity__documents_AUD(REV, REVTYPE, ACTIVITY_ID, documents_id)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, ACTIVITY_ID, documents_id
FROM  activity__documents;

insert into auditTest.address_AUD(id,REV, REVTYPE, address, city, state, zipCode, contact_id, country_id, type_id, investor_id)
SELECT id,(select max(id) from REVINFO) as REV,0,address, city, state, zipCode, contact_id, country_id, type_id, investor_id
from  address;

insert into auditTest.affiliate_AUD (id,REV, REVTYPE, hold, company_id, name_id, activity)
select id,(select max(id) from REVINFO) as REV,0, hold, company_id, name_id, activity
from  affiliate;

INSERT INTO auditTest.africinvest_entity_summary_AUD(id, REV, REVTYPE, active, name, subType, type,category, africinvestEntity_id)
select id,(select max(id)  from REVINFO) as REV,0 AS REVTYPE, active, name, subType, type,category, africinvestEntity_id
from  africinvest_entity_summary;

insert into auditTest.alert_assignee_AUD(id, REV, REVTYPE, name,type,assignee_id,deal_id)
select  id,(select max(id)  from REVINFO) AS REV,0,name,type,assignee_id,deal_id
from  alert_assignee;

insert into auditTest.alert_AUD(id, REV, REVTYPE, description, endDate, reminderBefore, startDate, fund_id, type_id, company_id, calendarEventSequence, calendarEventUID)
select  id,(select max(id)  from REVINFO) AS REV,0,description, endDate, reminderBefore, startDate, fund_id, type_id, company_id, calendarEventSequence, calendarEventUID
from  alert;

insert into auditTest.alert__assignees_AUD( REV, REVTYPE,Alert_id,assignees_id)
select  (select max(id)  from REVINFO) AS REV,0,Alert_id,assignees_id
from  alert__assignees;

INSERT INTO auditTest.bank_account_AUD(id, REV, REVTYPE, adress, beneficiaryBank, beneficiaryName, codeSWIFT, correspondentBank, correspondentBankAddress, correspondentBankCodeSWIFT, creationDate, ibanNumber, fundRaising_id, investor_id, spv_id)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, adress, beneficiaryBank, beneficiaryName, codeSWIFT, correspondentBank, correspondentBankAddress, correspondentBankCodeSWIFT, creationDate, ibanNumber, fundRaising_id, investor_id, spv_id
FROM  bank_account;

INSERT INTO auditTest.bank_account__documents_AUD(REV, REVTYPE,bank_account_id,documents_id)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, bank_account_id, documents_id
FROM  bank_account__documents;

INSERT INTO auditTest.benificial_owner_AUD( id,REV, REVTYPE, owned,usPerson,kycInvestor_id,name_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, owned,usPerson,kycInvestor_id,name_id
FROM  benificial_owner;

INSERT INTO auditTest.bidirectional_relation_parameter_AUD (id, REV, REVTYPE, active, sortRank, type, value, originalLink, reverseLink)
SELECT id, (SELECT max(id) FROM REVINFO) as REV, 0 AS REVTYPE, active, sortRank, type, value, originalLink, reverseLink
FROM  bidirectional_relation_parameter;

INSERT INTO auditTest.bidirectional_relation_AUD (id, REV, REVTYPE, description, originalLink, opposite_id, relationOwner_id, relationType_id)
SELECT id, (select max(id)  from REVINFO) as REV, 0 AS REVTYPE, description, originalLink, opposite_id, relationOwner_id, relationType_id
FROM  bidirectional_relation;

insert into auditTest.COMPANIES_INDUSTRY_AUD(REV, REVTYPE,COMPANY_ID,INDUSTRY_ID)
select 1 as REV,0,COMPANY_ID,INDUSTRY_ID
from COMPANIES_INDUSTRY;

insert into auditTest.COMPANIES_PROFILE_COUNTRY_AUD(REV, REVTYPE,LOCATION_ID,COMPANY_ID )
select  (select max(id)  from REVINFO) AS REV,0,LOCATION_ID,COMPANY_ID
from COMPANIES_PROFILE_COUNTRY;

INSERT INTO auditTest.COMPANIES_SECTORS_AUD(REV, REVTYPE, Company_id,SECTOR_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, Company_id,SECTOR_ID
FROM COMPANIES_SECTORS;

insert into auditTest.COMPANY_SECTORS_AUD(REV, REVTYPE,COMPANY_ID,INDUSTRY_ID)
select (select max(id) from REVINFO) as REV,0,COMPANY_ID,INDUSTRY_ID
from COMPANY_SECTORS;

INSERT INTO auditTest.CONTACT_CONTACTOWNERS_AUD(REV, REVTYPE, CONTACT_ID, CONTACTOWNER_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, CONTACT_ID, CONTACTOWNER_ID
FROM CONTACT_CONTACTOWNERS;

INSERT INTO auditTest.CONTACT_CONTACTOWNERS_SHORTCUTS_AUD(REV, REVTYPE, CONTACT_ID, CONTACTOWNER_SHORTCUT_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, CONTACT_ID, CONTACTOWNER_SHORTCUT_ID
FROM CONTACT_CONTACTOWNERS_SHORTCUTS;

INSERT INTO auditTest.CONTACT_INTRODUCERS_AUD(REV, REVTYPE, CONTACT_ID, INTRODUCER_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, CONTACT_ID, INTRODUCER_ID
FROM CONTACT_INTRODUCERS;

INSERT Into auditTest.cap_table_AUD (id, REV, REVTYPE, name, capitalization_id)
SELECT id, (select max(id) from REVINFO) as REV,0, name, capitalization_id
from  cap_table;

insert into auditTest.capital_call_and_dist_AUD(id, REV, REVTYPE, amount, creationDate, date, description, fund_id, investor_id, investorCfType_id)
SELECT id,(select max(id)  from REVINFO) as  REV,0 as REVTYPE, amount, creationDate, date, description, fund_id, investor_id, investorCfType_id
from  capital_call_and_dist;

insert into auditTest.capitalization_AUD(id, REV, REVTYPE, company_id)
select  id, (select max(id) from REVINFO) as REV,0,company_id
from  capitalization;

insert into auditTest.cashflow_fields_AUD(id, REV, REVTYPE,label)
select id, (select max(id) from REVINFO)as REV,0, label
from  cashflow_fields;

insert into auditTest.cashflow_parameters_configuration_AUD (id,REV, REVTYPE,displayed, mandatory, associatedField_id, transactionNature_id)
select id,(select max(id) from REVINFO)as REV,0,displayed, mandatory, associatedField_id, transactionNature_id
from   cashflow_parameters_configuration;

insert into auditTest.cashflows_statement_AUD(id, REV, REVTYPE, issueDate, type, fund_id, amountReceivedOnCreationOfRedeemableShares, bankInterest, cashAndCashEqAtBoP, cashAndCashEqAtEoP, dividendsPaid, dividendsReceived, movementsInCashAndCashEquivalents, netCashFromFinancingActivities, netCashInOperatingActivities, otherInterest, paymentsToServiceProviders, proceedsFromSaleOfInvestments, purchaseOfInvestments)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, issueDate, type, fund_id, amountReceivedOnCreationOfRedeemableShares, bankInterest, cashAndCashEqAtBoP, cashAndCashEqAtEoP, dividendsPaid, dividendsReceived, movementsInCashAndCashEquivalents, netCashFromFinancingActivities, netCashInOperatingActivities, otherInterest, paymentsToServiceProviders, proceedsFromSaleOfInvestments, purchaseOfInvestments from  cashflows_statement;

insert into auditTest.certification_AUD(id, REV, REVTYPE, futureYear, name, planned, year)
select id,(select max(id) from REVINFO) as REV,0,futureYear, name, planned, year
from  certification;

insert into auditTest.changes_in_net_assets_statement_AUD(id, REV, REVTYPE, issueDate, type, fund_id, adjustmentAfterCapitalizedFormationExpenses, gainOrLossForPeriod, netAssetsAttributableToHolders, netAssetsAttributableToPartners, netIncreaseFromShareTransactions, netIncreaseOrDecreaseInNetAssets, proceedsFromRedeemableSharesIssued, redemptionOfRedeemableShares)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, issueDate, type, fund_id, adjustmentAfterCapitalizedFormationExpenses, gainOrLossForPeriod, netAssetsAttributableToHolders, netAssetsAttributableToPartners, netIncreaseFromShareTransactions, netIncreaseOrDecreaseInNetAssets, proceedsFromRedeemableSharesIssued, redemptionOfRedeemableShares from  changes_in_net_assets_statement;

insert into  auditTest.checklist_instance_AUD (id, REV, REVTYPE,creationTime, definition, customChecklist_id)
select id,(select max(id) from REVINFO) as REV,0,creationTime, definition, customChecklist_id
from  checklist_instance;

INSERT INTO auditTest.co_investor_AUD(id, REV, REVTYPE, amount, instrument, currency_id, name_id, declined, invited, made, sourcedBy, reasonOfRejection, instrumentParam_id)
select id,(select max(id)  from REVINFO) AS REV,0, amount, instrument, currency_id, name_id, declined, invited, made, sourcedBy, reasonOfRejection, instrumentParam_id
FROM  co_investor;

insert into auditTest.committe_membership_AUD(id,REV, REVTYPE, endDate, startDate, type, company_id, name_id, representing_id, independant, himself, committeeMember_id, nameShortcut_id, representingShortcut_id)
select id,(select max(id) from REVINFO) as REV,0,endDate, startDate, type, company_id, name_id, representing_id, independant, himself, committeeMember_id, nameShortcut_id, representingShortcut_id
from  committe_membership;

INSERT INTO auditTest.committee_decision_parameter_AUD(id, REV, REVTYPE, active, sortRank, type, value, icon, isRejected)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, active, sortRank, type, value, icon, isRejected
FROM  committee_decision_parameter;

INSERT INTO auditTest.committee_follow_up_AUD(id, REV, REVTYPE, action, comment, discussion, status, topic, committeTopic_id, committeeDecision_id, committee_id, relatedTo_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,action, comment, discussion, status, topic, committeTopic_id, committeeDecision_id, committee_id, relatedTo_id
FROM  committee_follow_up;

INSERT INTO auditTest.committee_meeting_AUD(id, REV, REVTYPE, agenda, date, committeeLocation_id, committeeMemberType_id, committeeMembership_id, company_id, deal_id, fund_id, location_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,agenda, date, committeeLocation_id, committeeMemberType_id, committeeMembership_id, company_id, deal_id, fund_id, location_id
FROM  committee_meeting;

insert into auditTest.committee_member_AUD(id,REV, REVTYPE, committeeMemberShipParam_id, company_id)
select id, (select max(id) from REVINFO) as REV,0,committeeMemberShipParam_id, company_id
from  committee_member;

INSERT INTO auditTest.committee_membership_AUD(id, REV, REVTYPE, creationDate, committeeMemberType_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,creationDate, committeeMemberType_id
FROM  committee_membership;

insert into auditTest.committee_operation_AUD (id,REV, REVTYPE, active, creationDate, label, operation, committeeMeetingType_id)
select id,(select max(id) from REVINFO)as REV,0,active, creationDate, label, operation, committeeMeetingType_id
from  committee_operation;

INSERT INTO auditTest.committee_participant_AUD(id, REV, REVTYPE, creationDate, permanent, committee_id, user_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,creationDate, permanent, committee_id, user_id
FROM  committee_participant;

INSERT INTO auditTest.committee_topic_AUD(id, REV, REVTYPE, description, topic, relatedTo_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,description, topic, relatedTo_id
FROM  committee_topic;

INSERT INTO auditTest.committee_user_membership_AUD(id, REV, REVTYPE, permanent, voting, executiveCommitteeTitle_id, membership_id, user_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, permanent, voting, executiveCommitteeTitle_id, membership_id, user_id
FROM  committee_user_membership;

INSERT Into auditTest.CompanyKeyDateParameter_AUD (id, REV, REVTYPE, active, sortRank, value, yearDate)
select id,(select max(id)  from REVINFO) AS REV,0, active, sortRank, value, yearDate FROM CompanyKeyDateParameter;

insert into auditTest.company_key_date_AUD(id, REV, REVTYPE, date,company_id,companyKeyParameter_id)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE, date,company_id,companyKeyParameter_id
from  company_key_date;

INSERT INTO auditTest.company_metric_responsible_AUD(id, REV, REVTYPE, categoryParam_id, company_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, categoryParam_id, company_id
FROM  company_metric_responsible;

insert into auditTest.company_portal_user_AUD(id,REV, REVTYPE, creationDate, disabled, email, enabled, firstName, lastName, locked, login, mustChangedPassword, nbFailed, password, timeFailed, company_id)
select id,(select max(id) from REVINFO) as REV,0,creationDate, disabled, email, enabled, firstName, lastName, locked, login, mustChangedPassword, nbFailed, password, timeFailed, company_id
from  company_portal_user;

INSERT INTO auditTest.company_profile_metric_config_AUD(id, REV, REVTYPE, adaptable, numberOfColumn, sortColumn, companyProfile_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, adaptable, numberOfColumn, sortColumn, companyProfile_id
FROM  company_profile_metric_config;

insert into auditTest.company_profile_AUD (id,REV, REVTYPE, description, name, office_id)
select id,(select max(id) from REVINFO) as REV,0,description, name, office_id
from  company_profile;

insert into auditTest.company_status_config_AUD(id, REV, REVTYPE, companyStatus, dealCardinality)
select  id, (select max(id) from REVINFO) as REV,0, companyStatus, dealCardinality
from  company_status_config;

INSERT INTO auditTest.company_status_definition_AUD(id, REV, REVTYPE,creationDate)
select  id, (select max(id) from REVINFO) as REV,0,creationDate
from  company_status_definition;

insert into auditTest.CompanyTags_AUD( REV, REVTYPE,company_id,AFRICINVESTENTITYSUMMARY_ID)
select  (select max(id) from REVINFO) as REV,0 as REVTYPE,company_id,AFRICINVESTENTITYSUMMARY_ID
from CompanyTags;

INSERT Into auditTest.company_AUD (id, REV, REVTYPE,phone,entityType,fullAddress_id,category,type_id,
                                    address, companyStatus, dateOfStartOfActivity, ebitda, equity,
                                    identificationDate, incorporationDate, name, netIncome, totalAssets,
                                    turnover, website, financialsCurrency_id, eAndgCategory_id, exitOutlook_id,
                                    legalForm_id, office_id, parentGroup_id, status_id, monitoringCategory_id,
                                    africinvestSector_id, country_id, shortName, totalNumberOfShares, entitySubType,
                                    businessDescription, exitValoDate, investmentDate, netDebt, numberOfEmployees,
                                    shareholdingText, alias, financialESGSector_id, shareholdingStats_id, dropboxLink,
                                    auditors_id, asOfYear, identificationYear, anticipatedOwnership, companyLogo_id, active,
                                    dynamicCompanyStatus, KeyStakeholders, equityCapitalAtTheBoardOfTheDirector,
                                    expectedInvestmentDate, femaleLed, numberOfBoardSeats, shareholdingPercentage,
                                    yearOfStartOfActivity, youthLed, businessModelType_id, equityCapitalRepresentative_id,
                                    description, smeMfi, companyOwner_id, delegation_id, governorate_id,uniqueIdentifier, rib)
select id,(select max(id)  from REVINFO) AS REV,0,phone, entityType,fullAddress_id,category,type_id, address, companyStatus, dateOfStartOfActivity, ebitda, equity, identificationDate, incorporationDate, name, netIncome, totalAssets, turnover, website, financialsCurrency_id, eAndgCategory_id, exitOutlook_id, legalForm_id, office_id, parentGroup_id, status_id, monitoringCategory_id, africinvestSector_id, country_id, shortName, totalNumberOfShares, entitySubType, businessDescription, exitValoDate, investmentDate, netDebt, numberOfEmployees, shareholdingText, alias, financialESGSector_id, shareholdingStats_id, dropboxLink, auditors_id, asOfYear, identificationYear, anticipatedOwnership, companyLogo_id, active, dynamicCompanyStatus, KeyStakeholders, equityCapitalAtTheBoardOfTheDirector, expectedInvestmentDate, femaleLed, numberOfBoardSeats, shareholdingPercentage, yearOfStartOfActivity, youthLed, businessModelType_id, equityCapitalRepresentative_id, description, smeMfi, companyOwner_id, delegation_id, governorate_id, uniqueIdentifier, rib
from  company;

INSERT INTO auditTest.Company_AfricinvestEntity_AUD(REV, REVTYPE, Company_id,contacts_id)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, Company_id,contacts_id
FROM Company_AfricinvestEntity;

INSERT INTO auditTest.comparator_chart_point_AUD(id, REV, REVTYPE, name, x, y)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, name, x, y
FROM  comparator_chart_point;

INSERT INTO auditTest.comparator_parameters_AUD(id, REV, REVTYPE, name)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,name
FROM  comparator_parameters;

insert into auditTest.comprehensive_income_statement_AUD(id, REV, REVTYPE, issueDate, type, fund_id, administrationFees, bankCharges, complianceAndRegulatoryFees, custodianFees, directorsFees, dividendIncome, equalisationIncome, foreignExchangeDifference, interestIncome, investmentCommitteeFees, investmentManagerFees, legalAndProfessionalFees, netMovementInNetAssets, otherExpenses, otherNetChangesOfFinancialAssets, professionalIndemnityFees, realizedGainLoss, totalNetIncome, totalOperatingExpenses, transactionCost)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, issueDate, type, fund_id, administrationFees, bankCharges, complianceAndRegulatoryFees, custodianFees, directorsFees, dividendIncome, equalisationIncome, foreignExchangeDifference, interestIncome, investmentCommitteeFees, investmentManagerFees, legalAndProfessionalFees, netMovementInNetAssets, otherExpenses, otherNetChangesOfFinancialAssets, professionalIndemnityFees, realizedGainLoss, totalNetIncome, totalOperatingExpenses, transactionCost from  comprehensive_income_statement;

insert into auditTest.contact_info_AUD(id, REV, REVTYPE, exclusive, infoType, main, value, type_id)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE, exclusive, infoType, main, value,type_id
from  contact_info;

INSERT INTO auditTest.ContactTags_AUD( REV, REVTYPE, CONTACT_ID, AFRICINVESTENTITYSUMMARY_ID)
select (select max(id) from REVINFO) as REV,0 as REVTYPE,CONTACT_ID, AFRICINVESTENTITYSUMMARY_ID
from ContactTags;

INSERT INTO auditTest.contact_AUD(id, REV, REVTYPE, entitySubType, entityType, address, background, creationDate, disabled, fatcaDescription, fatcaStatusType, firstName, haveReputationIssues, howDoWeMeet, introducedDate, isPep, issuesDescription, jobTitle, lastName, linkedToPrivateEquity, linkedToSFC, mainMail, mainPhone, pepDescription, businessCard_id, employee_id, employerShortcut_id, importance_id, parentGroup_id, profilePicture_id, status_id, Job_id)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE, entitySubType, entityType, address, background, creationDate, disabled, fatcaDescription, fatcaStatusType, firstName, haveReputationIssues, howDoWeMeet, introducedDate, isPep, issuesDescription, jobTitle, lastName, linkedToPrivateEquity, linkedToSFC, mainMail, mainPhone, pepDescription, businessCard_id, employee_id, employerShortcut_id, importance_id, parentGroup_id, profilePicture_id, status_id, Job_id
from  contact;

INSERT INTO auditTest.contact__bidirectional_relations_AUD (REV, contact_id, bidirectionalRelations_id, REVTYPE)
SELECT (SELECT max(id) FROM REVINFO) as REV, contact_id, bidirectionalRelations_id, 0 AS REVTYPE
FROM  contact__bidirectional_relations;

insert into auditTest.contact__info_AUD(REV, REVTYPE,contact_id, info_id)
select (select max(id) from REVINFO) as REV,0,contact_id, info_id
from  contact__info;

insert into auditTest.Country_AUD(id,REV, REVTYPE, active, name, genericName, longitude, latitude, sortRank, subRegion_id)
SELECT id,(select max(id) from REVINFO) as REV,0,active, name,genericName, longitude, latitude, sortRank, subRegion_id
from Country;

INSERT INTO auditTest.cross_formula_AUD(id, REV, REVTYPE, identifier, metricKey, metricName, operation, periodicity, yearEnd, yearStart, scenario_id, template_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,identifier, metricKey, metricName, operation, periodicity, yearEnd, yearStart, scenario_id, template_id
FROM  cross_formula;

INSERT INTO auditTest.Currency_AUD(id,REV,REVTYPE,active,name, reference, sortRank, defaultCurrency)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,active,name, reference, sortRank, defaultCurrency
FROM  Currency;

insert into auditTest.custom_checklist_AUD (id, REV, REVTYPE,description, name)
SELECT id,(select max(id) from REVINFO) as REV,0,description, name
FROM  custom_checklist;

INSERT INTO auditTest.custom_field_value_AUD( REV, REVTYPE,submitted_form_id,custom_field_id,value)
select (select max(id)  from REVINFO) as REV,0 as REVTYPE,submitted_form_id,custom_field_id,value
from  custom_field_value;

INSERT INTO auditTest.custom_form_AUD(id, REV, REVTYPE, created_at,entityScope,updated_at)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, created_at,entityScope,updated_at
from  custom_form;

INSERT INTO auditTest.custom_workflow_AUD (id, REV, REVTYPE,description, name)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,description, name
FROM  custom_workflow;

insert into auditTest.DYNAMIC_ACCESS_CONFIGURATION_ROLES_AUD(rev,revtype, config_id, role_id)
select (select max(id)  from REVINFO) AS REV,0,config_id, role_id
from DYNAMIC_ACCESS_CONFIGURATION_ROLES;

INSERT INTO auditTest.deal_life_cycle_AUD (id, REV, REVTYPE, currentStatus_id, deal_id)
select id,(select max(id)  from REVINFO) AS REV,0,  currentStatus_id, deal_id
from  deal_life_cycle;

INSERT Into auditTest.deal_status_AUD (id, REV, REVTYPE,dead, name, onHold)
select id,(select max(id)  from REVINFO) AS REV,0,dead, name, onHold
from  deal_status;

INSERT Into auditTest.deal_AUD (id, REV, REVTYPE,DTYPE, asofdate, confidential, creationdate, dropboxlink,  eqfcy, eqlcy,
                                 icapproval, icapprovaldate, investmenttype,
                                 postmoneyeval, premoneyeval, priceearning, pricetobook, quasieqfcy, quasieqlcy,
                                 salaries, sales, sourcename, sourcingcontext,  company_id, currency_id, currentfollowondeal_id,
                                 firstinvestment_id, secondinvestment_id, operationtype_id, quality_id, sourcetype_id, team_id, parentdeal_id, coinvdescriptionapprovedtransaction, coinveqfcy,
                                 coinveqlcy, coinvicapproval, coinvicapprovaldate, coinvquasieqfcy, coinvquasieqlcy, disabled, substatus_id, comments, descriptionapprovedtransaction, loanagr, reasonofrejection,
                                 shareholdersagr, soughttransaction, useoffunds, coinvestedfund_id, cashin, cashinamount, cashout,
                                 cashoutamount, identifiedrisk, investmentthesis, hotdeal_id, exitvalodate, investmentdate, spv_id,
                                 deallead_id, dealowner_id, screeningmemolink, impactthesis, dynamicdealteam_id, kpis, ticketsize,
                                 analyst_id, associate_id, source_id, transaction,  investmenttypeekuity_id,
                                 investmentTypeparameter_id, approved, investmentprofile,
                                 investmentopportunityequityvalue, officersanddirectorsinfo, investmentrange_id)
select id,(select max(id)  from REVINFO),0,DTYPE, asofdate, confidential, creationdate, dropboxlink,  eqfcy, eqlcy,
       icapproval, icapprovaldate, investmenttype,
       postmoneyeval, premoneyeval, priceearning, pricetobook, quasieqfcy, quasieqlcy,
       salaries, sales, sourcename, sourcingcontext,   company_id, currency_id, currentfollowondeal_id,
       firstinvestment_id, secondinvestment_id, operationtype_id,
       quality_id, sourcetype_id, team_id, parentdeal_id, coinvdescriptionapprovedtransaction, coinveqfcy,
       coinveqlcy, coinvicapproval, coinvicapprovaldate, coinvquasieqfcy, coinvquasieqlcy, disabled, substatus_id, comments,
       descriptionapprovedtransaction, loanagr, reasonofrejection, shareholdersagr,
       soughttransaction, useoffunds, coinvestedfund_id, cashin, cashinamount, cashout, cashoutamount,
       identifiedrisk, investmentthesis, hotdeal_id, exitvalodate, investmentdate, spv_id, deallead_id, dealowner_id,
       screeningmemolink, impactthesis, dynamicdealteam_id, kpis, ticketsize, analyst_id, associate_id, source_id, transaction,
    investmenttypeekuity_id, investmentTypeparameter_id, approved, investmentprofile,
    investmentopportunityequityvalue, officersanddirectorsinfo, investmentrange_id
FROM  deal;

INSERT INTO auditTest.delegation_task_AUD(id, REV, REVTYPE, creationDate, description, taskId, tasktype, delegate_id, sender_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,creationDate, description, taskId, tasktype, delegate_id, sender_id
FROM  delegation_task;

INSERT INTO auditTest.delegation_AUD(id, REV, REVTYPE, genericName, active, latitude, longitude, name, regionalDevelopmentArea, sortRank, governorate_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, genericName, active, latitude, longitude, name, regionalDevelopmentArea, sortRank, governorate_id
FROM  delegation;

INSERT INTO auditTest.deliverable_period_identifier_AUD(id, REV, REVTYPE, exactDate, identifier, periodOrDate, periodType, value, year, yearType, scenario_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,exactDate, identifier, periodOrDate, periodType, value, year, yearType, scenario_id
FROM  deliverable_period_identifier;

INSERT INTO auditTest.deliverable_period_task_instance_AUD(id, REV, REVTYPE, periodIdentifier_id, taskInstance_id, templateData_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,periodIdentifier_id, taskInstance_id, templateData_id
FROM  deliverable_period_task_instance;

INSERT INTO auditTest.deliverable_task_dispatch_AUD(id, REV, REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, templateSelectionStrategy, deliverableTaskRequest_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,archived,creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, templateSelectionStrategy, deliverableTaskRequest_id
FROM  deliverable_task_dispatch;

INSERT INTO auditTest.deliverable_task_instance_validation_AUD(id, REV, REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, deliverableTaskInstance_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, deliverableTaskInstance_id
FROM  deliverable_task_instance_validation;

INSERT INTO auditTest.deliverable_task_instance_AUD(id, REV, REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, archivedTaskForCompany, validationType, companyValidator_id, taskDispatch_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, archivedTaskForCompany, validationType, companyValidator_id, taskDispatch_id
FROM  deliverable_task_instance;

INSERT INTO auditTest.deliverable_task_request_AUD(id, REV, REVTYPE, disabled, isPreSendingResponsiblesChecked, isValidationResponsiblesChecked, lastSendingDate, name, periodicity, templateSelectionStrategy)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,disabled, isPreSendingResponsiblesChecked, isValidationResponsiblesChecked, lastSendingDate, name, periodicity, templateSelectionStrategy
FROM  deliverable_task_request;

INSERT INTO auditTest.document_AUD (id, REV, REVTYPE,description, name, path, uniqueName, company_id, contact_id,
                                     esgCompany_id, docDate, affiliateCompany_id, shareholdingCompany_id, isObsolete, uploadDate, year,
                                     africinvestEntity_id, category_id, deal_id, owner_id, documentName)
select id,(select max(id)  from REVINFO) AS REV,0,description, name, path, uniqueName, company_id, contact_id,
       esgCompany_id, docDate, affiliateCompany_id, shareholdingCompany_id, isObsolete, uploadDate, year,
    africinvestEntity_id, category_id, deal_id, owner_id, documentName
from  document;

insert into auditTest.drawdown_distribution_stats_AUD(id, REV, REVTYPE, cumulativeContribution, cumulativeDistribution, cumulativeDividendsDistribution, cumulativeDrawdownContribution, cumulativeIssuedNbOfShares, cumulativeNonRecallableDistribution, cumulativeRecallableDistribution, cumulativeRedeemedNbOfShares, dividends, netCapitalContribution, nonRecallable, numberOfShares, percentageShareholding, recallable, shareValuePerUnit, sharesIssued, unfundedCommitment, drawdown_id, investor_id)
select id,(select max(id) from REVINFO) AS REV,0 as REVTYPE, cumulativeContribution, cumulativeDistribution, cumulativeDividendsDistribution, cumulativeDrawdownContribution, cumulativeIssuedNbOfShares, cumulativeNonRecallableDistribution, cumulativeRecallableDistribution, cumulativeRedeemedNbOfShares, dividends, netCapitalContribution, nonRecallable, numberOfShares, percentageShareholding, recallable, shareValuePerUnit, sharesIssued, unfundedCommitment, drawdown_id, investor_id
from  drawdown_distribution_stats;

insert into auditTest.drawdown_sub_type_record_AUD(id, REV, REVTYPE, amount, amountPercentage, checked, date, recallable, drawdownSubType_id, fundCashflow_id, investor_id)
select  id,(select max(id) from REVINFO) AS REV,0 as REVTYPE, amount, amountPercentage, checked, date, recallable, drawdownSubType_id, fundCashflow_id, investor_id
from  drawdown_sub_type_record;

insert into auditTest.drawdown_sub_type_AUD(id, REV, REVTYPE, allocationType, amount, date, label, orderInDrawdown, company_id, drawdown_id, investorCashflowType_id)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE, allocationType, amount, date, label, orderInDrawdown, company_id, drawdown_id, investorCashflowType_id
from  drawdown_sub_type;

insert into auditTest.drawdown_AUD(id, REV, REVTYPE, date, label, orderInNotice, type, notice_id)
SELECT id,(select max(id) from REVINFO) as REV,0 as REVTYPE, date, label, orderInNotice, type, notice_id
from  drawdown;

INSERT INTO auditTest.dynamic_deal_team_AUD (id,REV, REVTYPE,TEAM_DEFINITION_ID)
select id,(select max(id)  from REVINFO) AS REV,0,TEAM_DEFINITION_ID
FROM  dynamic_deal_team;

INSERT INTO auditTest.dynamic_fund_team_AUD (id,REV, REVTYPE,TEAM_DEFINITION_ID)
select id,(select max(id)  from REVINFO) AS REV,0,TEAM_DEFINITION_ID
FROM  dynamic_fund_team;

insert into auditTest.dynamic_life_cycle_AUD(id,REV, REVTYPE, DEAL_ID, WORKFLOW_DEFINITION_ID, WORKFLOW_INSTANCE_ID)
select id,(select max(id)  from REVINFO) AS REV,0, DEAL_ID, WORKFLOW_DEFINITION_ID, WORKFLOW_INSTANCE_ID
from  dynamic_life_cycle;

INSERT INTO auditTest.dynamic_link_AUD(REV, REVTYPE, id, description, entityName, entityType, linkSubType, linkType,
                                        typeIdentifier, company_id, contact_id, deal_id, entitySummary_id, fund_id,
                                        investor_id, user_id, relationRelated, fundRaising_id, fundContacts_id)
select (select max(id) from REVINFO) as REV,
       0                             as REVTYPE,
       id,
       description,
       entityName,
       entityType,
       linkSubType,
       linkType,
       typeIdentifier,
       company_id,
       contact_id,
       deal_id,
       entitySummary_id,
       fund_id,
       investor_id,
       user_id,
       relationRelated,
       fundRaising_id,
       fundContacts_id
from  dynamic_link;

INSERT INTO auditTest.dynamic_role_based_access_configuration_AUD(id, REV, REVTYPE, relatedTo_id, generatedRole_id)
select id,(select max(id)  from REVINFO) AS REV,0, relatedTo_id, generatedRole_id
FROM  dynamic_role_based_access_configuration;

insert into auditTest.dynamic_status_modification_request_AUD(id, REV, REVTYPE,date, validated, applicant_id, checkListData_id, deal_id, requestedStatus_id,transitionItem_id)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE, date, validated, applicant_id, checkListData_id, deal_id, requestedStatus_id,transitionItem_id
from  dynamic_status_modification_request;

INSERT INTO auditTest.esg_action_plan_AUD(id,REV, REVTYPE, comment, correctiveAction, plannedCompletionDate, plannedStartDate, progress, reviewDate, company_id, completionIndicator_id, severity_id, standardPerformance_id, deliverable, responsible, plannedCompletionDateState, finding, issue, resourcesCapEx, resourcesOpEx, concernedCountry_id, creationDate)
select id, (select max(id) from REVINFO) AS REV,0, comment, correctiveAction, plannedCompletionDate, plannedStartDate, progress, reviewDate, company_id, completionIndicator_id, severity_id, standardPerformance_id, deliverable, responsible, plannedCompletionDateState, finding, issue, resourcesCapEx, resourcesOpEx, concernedCountry_id, creationDate
from  esg_action_plan;

insert into auditTest.EVENT_REGION_AUD( REV, REVTYPE,REGION_ID,EVENT_ID)
select  1 as REV,0 as REVTYPE,REGION_ID,EVENT_ID
from EVENT_REGION;

INSERT INTO auditTest.EXTERNAL_PARTICIPANTS_AUD(REV, REVTYPE, ACTIVITY_ID, PARTICIPANT_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, ACTIVITY_ID, PARTICIPANT_ID
FROM EXTERNAL_PARTICIPANTS;

INSERT INTO auditTest.edm_category_AUD(id, REV, REVTYPE, active, name, sortRank, parentFolder_id)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE, active, name, sortRank, parentFolder_id
from  edm_category;

INSERT INTO auditTest.enhancement_AUD (id,REV, REVTYPE, description, type_id, year)
select id,(select max(id)  from REVINFO) AS REV,0, description, type_id, year
From  enhancement;

insert into auditTest.entity_configuration_AUD (id,REV, REVTYPE, accessRightValidationRequired, deleteValidationRequired, includeSuperAdminForDeleteValidation, includeSuperAdminForRbacValidation, relatedEntityType)
select id, (select max(id) from REVINFO) as REV,0,accessRightValidationRequired, deleteValidationRequired, includeSuperAdminForDeleteValidation, includeSuperAdminForRbacValidation, relatedEntityType
from  entity_configuration;

insert into auditTest.event_AUD (id, REV, REVTYPE, endDate, eventName, startDate, eventType_id)
select id,(select max(id) from REVINFO) as REV,0, endDate, eventName, startDate, eventType_id
from  event;

INSERT INTO auditTest.exit_outlook_AUD(id, REV, REVTYPE, active, dateStartProcess, expectedExitQuarter, potential, year, expectedExitOne_id, expectedExitTwo_id, deal_id, done, expectedExitThree)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, active, dateStartProcess, expectedExitQuarter, potential, year,expectedExitOne_id, expectedExitTwo_id, deal_id, done, expectedExitThree
FROM  exit_outlook;

insert into auditTest.exit_term_AUD(id,REV, REVTYPE, asOfDate, exitCharacteristics, multipleComment, multipleEbitda, multipleSales, netDebt, netEquity, netIncome, numberOfEmployees, postmoneyEval, premoneyEval, priceEarning, priceToBook, salaries, sales, totalAssets, withholdingTax, currency_id, exitType_id)
select id,(select max(id) from REVINFO) as REV,0, asOfDate, exitCharacteristics, multipleComment, multipleEbitda, multipleSales, netDebt, netEquity, netIncome, numberOfEmployees, postmoneyEval, premoneyEval, priceEarning, priceToBook, salaries, sales, totalAssets, withholdingTax, currency_id, exitType_id
from  exit_term;

insert into auditTest.FUNDDOCUMENTACCESSCONFIG_AUTHROLES_AUD(rev, revtype, funddocumentaccessconfig_id, authRoles_id)
select (select max(id)  from REVINFO) AS REV,0,funddocumentaccessconfig_id, authRoles_id
from FUNDDOCUMENTACCESSCONFIG_AUTHROLES;

insert into auditTest.FUNDDOCUMENTACCESSCONFIG_BLACKLISTUSER_AUD(rev, revtype,funddocumentaccessconfig_id,blacklist_id )
select (select max(id)  from REVINFO) AS REV,0,funddocumentaccessconfig_id, blacklist_id
from FUNDDOCUMENTACCESSCONFIG_BLACKLISTUSER;

insert into auditTest.FUNDDOCUMENTACCESSCONFIG_RELATEDROLES_AUD(rev,revtype, funddocumentaccessconfig_id, relatedroles_id)
select (select max(id)  from REVINFO) AS REV,0,funddocumentaccessconfig_id, relatedroles_id
from FUNDDOCUMENTACCESSCONFIG_RELATEDROLES;

insert into auditTest.FUNDDOCUMENTACCESSCONFIG_WHITELISTUSER_AUD(rev, revtype,funddocumentaccessconfig_id, whitelist_id)
select (select max(id)  from REVINFO) AS REV,0,funddocumentaccessconfig_id, whitelist_id
from FUNDDOCUMENTACCESSCONFIG_WHITELISTUSER;

insert into auditTest.FUND_ACCOMPOSITION_AUD(REV, REVTYPE,FUND_ID , ACCOMPOSITION_ID)
SELECT (select max(id) from REVINFO) as REV,0,FUND_ID , ACCOMPOSITION_ID
from FUND_ACCOMPOSITION;

insert into auditTest.FUND_ICCOMPOSITION_AUD(REV, REVTYPE,FUND_ID , ICCOMPOSITION_ID)
SELECT (select max(id) from REVINFO) as REV,0,FUND_ID , ICCOMPOSITION_ID
from FUND_ICCOMPOSITION;

insert into auditTest.FUND_KEYPERSON_AUD( REV, REVTYPE,FUND_ID,KEYPERSON_ID)
select  (select max(id) from REVINFO) as REV,0 as REVTYPE,FUND_ID,KEYPERSON_ID
from FUND_KEYPERSON;

insert into auditTest.FUND_LEGALREPRESENTATIVE_AUD( REV, REVTYPE,FUND_ID,LEGALREPRESENTATIVE_ID)
select  (select max(id) from REVINFO) as REV,0 as REVTYPE,FUND_ID,LEGALREPRESENTATIVE_ID
from FUND_LEGALREPRESENTATIVE;

INSERT INTO auditTest.FUND_MANAGEMENTCOMPANY_AUD(REV, REVTYPE, FUND_ID,MANAGEMENTCOMPANY_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE,FUND_ID ,MANAGEMENTCOMPANY_ID
FROM FUND_MANAGEMENTCOMPANY;

insert into auditTest.FUND_REGION_AUD(REV, REVTYPE,FUND_ID , REGION_ID)
SELECT (select max(id) from REVINFO) as REV,0,FUND_ID , REGION_ID
from FUND_REGION;

insert into auditTest.fees_history_AUD(id, REV, REVTYPE, date, description, invoicedInLcy, paidInFcy, paidInLcy, invoiceUploadedby_id, fees_id)
select id,(select max(id)  from REVINFO) AS REV,0,date, description, invoicedInLcy, paidInFcy, paidInLcy, invoiceUploadedby_id, fees_id
from  fees_history;

INSERT INTO auditTest.fees_AUD (id, REV, REVTYPE,  amountToBeReInvoiced, approvedBudgetInLcy, creationDate, date, description, scopeOfServices, advisor_id, classification_id, currency_id, deal_id, provider_id)
select id,(select max(id)  from REVINFO) AS REV,0, amountToBeReInvoiced, approvedBudgetInLcy, creationDate, date, description, scopeOfServices, advisor_id, classification_id, currency_id, deal_id, provider_id
from  fees;

insert into auditTest.fiche_esg_AUD (id,REV, REVTYPE,actionPlanDate, bioConvAndSustNatResMan, commHealthSafeSec, culturalHeritage, indigenousPeoples, labAndworkCond, landAquiAndInvolReset, pollPrevent, socialAndEnvirAssess,kmFromCapital, posInFund, towns, affordableAndCleanEnergy,cleanWaterandSanitation, climateAction, decentWorkandEconomicGrowth, genderEquality,goodHealthandWellBeingforPeople, industryInnovationandInfrastructure, lifeBelowWater, lifeOnLand, noPoverty, partnershipsfortheGoals, peaceJusticeandStrongInstitutions, qualityEducation,reducedInequalities, responsibleConsumptionandProduction, sustainableCitiesandCommunities,zeroHunger, developmentImpactStory, dropboxLink, eAndgCategory_id, numberOfSites,otherPrimaryMarket, actionPlanStatus_id, currentGrade_id, currentScoring_id, gradeAtEntry_id,environmentalRisk_id, governanceRisk_id, socialRisk_id, scoringAtEntry_id, currentScoringCustom,scoringAtEntryCustom)
select id,(select max(id) from REVINFO)as REV,0,actionPlanDate, bioConvAndSustNatResMan, commHealthSafeSec, culturalHeritage,
       indigenousPeoples, labAndworkCond, landAquiAndInvolReset, pollPrevent, socialAndEnvirAssess,
       kmFromCapital, posInFund, towns, affordableAndCleanEnergy,
       cleanWaterandSanitation, climateAction, decentWorkandEconomicGrowth, genderEquality,
       goodHealthandWellBeingforPeople, industryInnovationandInfrastructure, lifeBelowWater, lifeOnLand,
       noPoverty, partnershipsfortheGoals, peaceJusticeandStrongInstitutions, qualityEducation,
       reducedInequalities, responsibleConsumptionandProduction, sustainableCitiesandCommunities,
       zeroHunger, developmentImpactStory, dropboxLink, eAndgCategory_id, numberOfSites,
       otherPrimaryMarket, actionPlanStatus_id, currentGrade_id, currentScoring_id, gradeAtEntry_id,
       environmentalRisk_id, governanceRisk_id, socialRisk_id, scoringAtEntry_id, currentScoringCustom,
       scoringAtEntryCustom
from  fiche_esg;

insert into auditTest.financial_position_statement_AUD(id, REV, REVTYPE, issueDate, type, fund_id, accruedExpenses, capitalisationOfFormationExpenses, cashAndCashEquivalents, financialAssets, netAssets, payables, receivablesAndRepayments, totalAssets, totalLiabilities)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, issueDate, type, fund_id, accruedExpenses, capitalisationOfFormationExpenses, cashAndCashEquivalents, financialAssets, netAssets, payables, receivablesAndRepayments, totalAssets, totalLiabilities
from  financial_position_statement;

INSERT INTO auditTest.financial_type_AUD(id,REV,REVTYPE,active,reduced,sortRank,value)
select id,(select max(id)  from REVINFO) as REV,1  as REVTYPE,active,reduced,sortRank,value
from  financial_type;

insert into auditTest.Forex_AUD (id, REV, REVTYPE, active, date, sortRank, currency_id)
select id, (select max(id)  from REVINFO) AS REV,0 as REVTYPE, active, date, sortRank, currency_id
from Forex;

insert into auditTest.fund_cashflow_AUD(id,REV, REVTYPE, amountInFcy, amountInLcy, averageCostPricePerShare, balanceLoan, cessionDate, creationDate, date, ebitdaMultiple, exchangeRate, nominalValue, numberOfCB, numberOfShares, partCedeeDebt, partCedeeEquity, partNonCedeeDebt, partNonCedeeEquity, partialExitCashflow, per, postMoneyValuation, preMoneyValuation, pricePerCB, pricePerShare, priceToBook, stockAction, unrealizadCashflow, company_id, exitType_id, fund_id, transactionNature_id, valuationMethod_id, description, multipleSales, yearOfReference, amountInvestedInSPV, loan_id, cashflowStage_id, sharePremium, options_id)
select  id,(select max(id) from REVINFO)as REV,0,amountInFcy, amountInLcy, averageCostPricePerShare, balanceLoan, cessionDate, creationDate, date, ebitdaMultiple, exchangeRate, nominalValue, numberOfCB, numberOfShares, partCedeeDebt, partCedeeEquity, partNonCedeeDebt, partNonCedeeEquity, partialExitCashflow, per, postMoneyValuation, preMoneyValuation, pricePerCB, pricePerShare, priceToBook, stockAction, unrealizadCashflow, company_id, exitType_id, fund_id, transactionNature_id, valuationMethod_id, description, multipleSales, yearOfReference, amountInvestedInSPV, loan_id, cashflowStage_id, sharePremium, options_id
from  fund_cashflow;

insert into auditTest.fund_contacts_AUD(id, REV, REVTYPE, creationDate, fund_id, investor_id)
SELECT id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, creationDate, fund_id, investor_id FROM  fund_contacts;

INSERT INTO auditTest.fund_document_access_config_AUD(id, REV, REVTYPE, deal_id, fund_id)
select id,(select max(id)  from REVINFO) AS REV,0, deal_id, fund_id
FROM  fund_document_access_config;

INSERT INTO auditTest.fund_document_category_access_AUD(id, REV, REVTYPE, category_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,category_id
FROM  fund_document_category_access;

INSERT Into auditTest.fund_raising_AUD (id, REV, REVTYPE,entitySubType, entityType, amount, approach, creationDate, high, low, fundName_id, fundRaisingStatus_id, investor_id, temperature_id)
select id,(select max(id)  from REVINFO) AS REV,0,entitySubType, entityType, amount, approach, creationDate, high, low, fundName_id, fundRaisingStatus_id, investor_id, temperature_id
FROM  fund_raising;

INSERT INTO auditTest.fund_shareholding_AUD (id, REV, REVTYPE,  closingDate,commitment,creationDate,closingType_id,fund_id,investor_id,investorVehicle_id)
select id,(select max(id)  from REVINFO),0, closingDate,commitment,creationDate,closingType_id,fund_id,investor_id,investorVehicle_id
from  fund_shareholding;

INSERT INTO auditTest.fund_status_parameter_AUD(id, REV, REVTYPE, active,displayedInDealSnapshot, sortRank,value)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,active,displayedInDealSnapshot, sortRank,value
from  fund_status_parameter;

INSERT INTO auditTest.fund_AUD(id, REV, REVTYPE, amount, auditor, administrator, capOnFundExpenses, address, carriedInterestArrangement, capOnOrganisationalExpenses, capOnBrokenDealFees, coInvestmentPolicy, creationDate, crossInvestmentPolicy, commitmentPeriod, endOfCommitmentPeriodDate, endOfCommitmentPeriodText, endOfFollowonPeriodDate, endOfFollowonPeriodText, firstClosingDate, followOnFunds, fundExpenses, fundTermDate, fundTermText, hurdleRate, investmentRange, investmentPeriodCriteria, incorporationNumber, juridiction, lastClosingDate, legalCounsel, linkToDocument, lpLgSplitPercent, legalFormDescription, managementFees, mgtFeesCommitmentPeriod, mgtFeesPostCommitmentPeriod, name, nextStep, observations, otherActivitiesManager, offeringAndOrganizatianalExpenses, reporting, riskManagement, shortName, regionDescription, TargetCompanyProfile, timeCommitmentKeyPerson, totalCommitment, shareValuePerUnit, entitySubType, entityType, bankAccount_id, currency_id, dynamicTeam_id, fundOwner_id, fundRaisingStatus_id, fundStatus_id, fundType_id, investorStatus_id, legalForm_id, probabilityOfClosing_id, team_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, amount, auditor, administrator, capOnFundExpenses, address, carriedInterestArrangement, capOnOrganisationalExpenses, capOnBrokenDealFees, coInvestmentPolicy, creationDate, crossInvestmentPolicy, commitmentPeriod, endOfCommitmentPeriodDate, endOfCommitmentPeriodText, endOfFollowonPeriodDate, endOfFollowonPeriodText, firstClosingDate, followOnFunds, fundExpenses, fundTermDate, fundTermText, hurdleRate, investmentRange, investmentPeriodCriteria, incorporationNumber, juridiction, lastClosingDate, legalCounsel, linkToDocument, lpLgSplitPercent, legalFormDescription, managementFees, mgtFeesCommitmentPeriod, mgtFeesPostCommitmentPeriod, name, nextStep, observations, otherActivitiesManager, offeringAndOrganizatianalExpenses, reporting, riskManagement, shortName, regionDescription, TargetCompanyProfile, timeCommitmentKeyPerson, totalCommitment, shareValuePerUnit, entitySubType, entityType, bankAccount_id, currency_id, dynamicTeam_id, fundOwner_id, fundRaisingStatus_id, fundStatus_id, fundType_id, investorStatus_id, legalForm_id, probabilityOfClosing_id, team_id
from   fund;

INSERT INTO auditTest.follow_up_AUD(id, REV, REVTYPE, description, dueDate, name, activity_id, status_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, description, dueDate, name, activity_id, status_id
from   follow_up;

insert into auditTest.gics_participation_AUD (id, REV, REVTYPE, percent, sector_id)
select id,(select max(id) from REVINFO) as REV,0,percent, sector_id
from  gics_participation;

insert into auditTest.gics_AUD(id,REV, REVTYPE, genericName)
select id,(select max(id) from REVINFO) as REV,0, genericName
from  gics;

INSERT INTO auditTest.governorate_AUD(id, REV, REVTYPE, genericName, active, latitude, longitude, name, sortRank, country_id)
select id, (select max(id) from REVINFO) AS REV,0, genericName, active, latitude, longitude, name, sortRank, country_id
FROM  governorate;

insert into auditTest.GroupIndustry_AUD(id,REV, REVTYPE, active, name, sector_id, genericName, sortRank)
select  id,(select max(id) from REVINFO) as REV,0 as REVTYPE, active, name, sector_id, genericName, sortRank
from GroupIndustry;

insert into auditTest.ICApprovalInstrumentType_AUD(id, REV, REVTYPE, active, hasFcy, sortRank, value)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE, active, hasFcy, sortRank, value
from ICApprovalInstrumentType;

INSERT INTO auditTest.INTERNAL_PARTICIPANTS_AUD(REV, REVTYPE, ACTIVITY_ID, PARTICIPANT_ID)
select (select max(id)  from REVINFO) AS REV,0 as REVTYPE, ACTIVITY_ID, PARTICIPANT_ID
FROM INTERNAL_PARTICIPANTS;

INSERT INTO auditTest.ic_approval_AUD (id, REV, REVTYPE, coIcApproval, fcyValue, lcyValue, deal_id, instrumentType_id, icApprovalInstrumentType_id)
select id,(select max(id)  from REVINFO) AS REV,0, coIcApproval, fcyValue, lcyValue, deal_id, instrumentType_id, icApprovalInstrumentType_id
from  ic_approval;

insert into auditTest.incident_AUD(id, REV, REVTYPE, actionsTaken, cause, contextualInfos, date, personEnvolved, time, workRelated, severity_id, type_id)
SELECT id,(select max(id) from REVINFO)as REV,0,actionsTaken, cause, contextualInfos, date, personEnvolved, time, workRelated, severity_id, type_id
from  incident;

insert into auditTest.Industry_AUD(id,REV, REVTYPE, active, name, groupIndustry_id, genericName, sortRank)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE,active, name, groupIndustry_id, genericName, sortRank
from Industry;

insert into auditTest.investement_cashflow_type_AUD (id, REV, REVTYPE, active, code, description, instrument, sign, sortRank, type)
select id,(select max(id) from REVINFO)as REV,0,active, code, description, instrument, sign, sortRank, type
from  investement_cashflow_type;

INSERT INTO auditTest.investment_entity_AUD (id, REV, REVTYPE, investmentSize, investmentEntity_id, initialTicket, potentialFollowOnInvestment)
select id,(select max(id)  from REVINFO) AS REV,0, investmentSize, investmentEntity_id, initialTicket, potentialFollowOnInvestment
from  investment_entity;

INSERT INTO auditTest.investment_type_parameter_AUD(id, REV, REVTYPE,active,sortRank,type,value,investmentType)
select id,(select max(id) from REVINFO) AS REV,0 as REVTYPE,active,sortRank,type,value,investmentType
FROM  investment_type_parameter;

insert into auditTest.investor_cashflow_type_AUD(id, REV, REVTYPE, active, category, code, defaultRecallableValue, description, recallable, sign, sortRank, type)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, active, category, code, defaultRecallableValue, description, recallable, sign, sortRank, type
from  investor_cashflow_type;

insert into auditTest.investor_portal_user_AUD(id,REV, REVTYPE, creationDate, disabled, email, enabled, firstName, lastName, locked, login, mustChangedPassword, nbFailed, password, timeFailed, image_id, investor_id)
select id,(select max(id) from REVINFO) as REV,0, creationDate, disabled, email, enabled, firstName, lastName, locked, login, mustChangedPassword, nbFailed, password, timeFailed, image_id, investor_id
from  investor_portal_user;

INSERT INTO auditTest.investor_AUD(id, REV, REVTYPE, entitySubType, entityType, about, activeDebtInvestorProvider, activePeInvestor, activeVcInvestor, adress, africaInvestor, aum, creationDate, disabled, establishmentDate, impactInvestor, institutionName, investorType, otherFundExposure, shortName, sourcedBy, status, website, investorOwner_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, entitySubType, entityType, about, activeDebtInvestorProvider, activePeInvestor, activeVcInvestor, adress, africaInvestor, aum, creationDate, disabled, establishmentDate, impactInvestor, institutionName, investorType, otherFundExposure, shortName, sourcedBy, status, website, investorOwner_id
FROM  investor;

INSERT INTO auditTest.investor__documents_AUD( REV, REVTYPE, investor_id, documents_id)
select  (select max(id) from REVINFO)+1 AS REV,0 as REVTYPE, investor_id, documents_id
FROM  investor__documents;

INSERT INTO auditTest.investor__relations_AUD( REV, REVTYPE, investor_id,relations_id)
select (select max(id) from REVINFO) AS REV,0 as REVTYPE, investor_id, relations_id
FROM  investor__relations;

INSERT INTO auditTest.kyc_investor_AUD( id,REV, REVTYPE,comment, crsStatus, fatcaStatus, investor_id, kycRisk_id)
select id,(select max(id) from REVINFO) AS REV,0 AS REVTYPE, comment, crsStatus, fatcaStatus, investor_id, kycRisk_id
FROM  kyc_investor;

INSERT INTO auditTest.kyc_investor__documents_AUD( REV, REVTYPE, kyc_investor_id,documents_id)
select (select max(id) from REVINFO) AS REV,0 as REVTYPE, kyc_investor_id,documents_id
FROM  kyc_investor__documents;

INSERT INTO auditTest.kyc_contact_AUD(id, REV, REVTYPE, fatcaDescription, fatcaStatusType, haveReputationIssues, isPep, issuesDescription, pepDescription
                                      ,contact_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,fatcaDescription, fatcaStatusType, haveReputationIssues, isPep, issuesDescription, pepDescription
     ,contact_id
FROM  kyc_contact;

INSERT INTO auditTest.loan_AUD (id, REV, REVTYPE,amount, capitalizedInterest, comment, duration, firstPayDate, name, periodicity, ratePercentage,
                                 signatureDate, totalInterests, type, company_id, maturityDate, convertible, fund_id, currency_id,
                                 spv_id, generateCashflow)
select id,(select max(id)  from REVINFO) AS REV,0,amount, capitalizedInterest, comment, duration, firstPayDate, name, periodicity, ratePercentage,
       signatureDate, totalInterests, type, company_id, maturityDate, convertible, fund_id, currency_id,
       spv_id, generateCashflow
from  loan;

INSERT Into auditTest.location_participation_AUD (id, REV, REVTYPE, percent, location_id)
SELECT id, (select max(id) from REVINFO) as REV,0,  percent, location_id
from  location_participation;

INSERT INTO auditTest.manual_task_AUD(id, REV, REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, documentAccessConfig_id, relatedAccessRightConfiguration_id, relatedDeal_id, relatedDocument_id, relatedEntity_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id, documentAccessConfig_id, relatedAccessRightConfiguration_id, relatedDeal_id, relatedDocument_id, relatedEntity_id
FROM  manual_task;

insert into auditTest.meeting_category_AUD(id, REV, REVTYPE, active, dead, exited, identified, inPortfolio, label, sortRank)
select id, (select max(id)from REVINFO) AS REV,0 as REVTYPE, active, dead, exited, identified, inPortfolio, label, sortRank
from  meeting_category;

INSERT INTO auditTest.meeting_AUD (id, REV, REVTYPE, meetingDate, subject, attachment_id, company_id, type_id, meetingCategory_id, sendInvitation)
select id,(select max(id)  from REVINFO) AS REV,0, meetingDate, subject, attachment_id, company_id, type_id, meetingCategory_id, sendInvitation
from  meeting;

INSERT INTO auditTest.metric_comparator_bloc_AUD(id, REV, REVTYPE, indicatorBloc_id, operationBloc_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,indicatorBloc_id, operationBloc_id
FROM  metric_comparator_bloc;

INSERT INTO auditTest.metric_comparator_chart_configuration_AUD(id, REV, REVTYPE, xTitle, yTitle)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, xTitle, yTitle
FROM  metric_comparator_chart_configuration;

INSERT INTO auditTest.metric_comparator_configuration_AUD(id, REV, REVTYPE, name, category_id, chartConfiguration_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,name, category_id, chartConfiguration_id
FROM  metric_comparator_configuration;

INSERT INTO auditTest.metric_comparator_indicator_bloc_AUD(id, REV, REVTYPE, identifier, metric_id, template_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, identifier, metric_id, template_id
FROM  metric_comparator_indicator_bloc;

INSERT INTO auditTest.metric_comparator_operation_bloc_AUD(id, REV, REVTYPE, operation, firstBloc_id, secondBloc_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, operation, firstBloc_id, secondBloc_id
FROM  metric_comparator_operation_bloc;

INSERT INTO auditTest.metric_configuration_AUD(id, REV, REVTYPE, adaptable, nbOfColumns, sort, categoryParam_id, company_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,adaptable, nbOfColumns, sort, categoryParam_id, company_id
FROM  metric_configuration;

INSERT INTO auditTest.metric_rule_AUD(id, REV, REVTYPE, name)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,name
FROM  metric_rule;

INSERT INTO auditTest.metric_section_AUD(id, REV, REVTYPE, active, creationDate, name, type, parentSection_id, specificMetricMeta_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,active, creationDate, name, type, parentSection_id, specificMetricMeta_id
FROM  metric_section;

INSERT INTO auditTest.metric_template_instance_review_AUD(id, REV, REVTYPE, creationDate, date, description, metricTemplateInstance_id, reviewer_id, templateData_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, creationDate, date, description, metricTemplateInstance_id, reviewer_id, templateData_id
FROM  metric_template_instance_review;

INSERT INTO auditTest.metric_template_instance_AUD(id, REV, REVTYPE, creationDate, date, mark, exactDate, identifier, periodOrDate, periodType, value, year, yearType, categoryParam_id, company_id, document_id, originalTemplateInstance_id, scenario_id, template_id, templateData_id, templateInstance_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, creationDate, date, mark, exactDate, identifier, periodOrDate, periodType, value, year, yearType, categoryParam_id, company_id, document_id, originalTemplateInstance_id, scenario_id, template_id, templateData_id, templateInstance_id
FROM  metric_template_instance;

INSERT INTO auditTest.metric_AUD(id, REV, REVTYPE, active, creationDate, identifier, name, reportingFormat, level_id, quantityType_id, subSection_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,active, creationDate, identifier, name, reportingFormat, level_id, quantityType_id, subSection_id
FROM  metric;

insert into auditTest.notice_AUD(id, REV, REVTYPE, dueDate, issueDate, purpose, subject, fund_id)
SELECT id,(select max(id) from REVINFO) as REV,0 as REVTYPE, dueDate, issueDate, purpose, subject, fund_id
from  notice;

insert into auditTest.Office_AUD(id, REV, REVTYPE, active, officeName, sortRank)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, active, officeName, sortRank
from Office;

INSERT INTO auditTest.ordered_parameter_AUD (id, REV, REVTYPE,  active, type, value, parameter_rank, sortRank, defaultValue)
select id,(select max(id)  from REVINFO) AS REV,0,  active, type, value, parameter_rank, sortRank, defaultValue
from  ordered_parameter;

INSERT INTO auditTest.other_deal_parameter_AUD(id, REV, REVTYPE,creationDate,section,value,deal_id,otherParameter_id)
select id,(select max(id) from REVINFO) AS REV,0 as REVTYPE,creationDate,section,value,deal_id,otherParameter_id
FROM  other_deal_parameter;

INSERT INTO auditTest.other_fund_AUD( id,REV, REVTYPE,description,fund_id,principalFund_id)
select id,(select max(id) from REVINFO) AS REV,0 AS REVTYPE, description,fund_id,principalFund_id
FROM  other_fund;

INSERT INTO auditTest.other_parameter_AUD(id, REV, REVTYPE, active, section,sortRank, value)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,active, section,sortRank, value
FROM  other_parameter;

INSERT INTO auditTest.other_team_AUD(id, REV, REVTYPE, description, email, name)
select id,(select max(id)  from REVINFO),0 as REVTYPE,description, email, name
FROM  other_team;

insert into auditTest.overview_fields_status_configuration_AUD(id, REV, REVTYPE, displayed, mandatory, associatedField_id, status_id)
select id, (select max(id) from REVINFO) as REV,0,displayed, mandatory, associatedField_id, status_id
from  overview_fields_status_configuration;

insert into auditTest.OverviewFields_AUD(id, REV, REVTYPE,label,labelKey,lastModification,mandatoryFieldsEnum,overviewFieldType,relatedEntityEnum,relatedFieldSetEnum,visibilityKey)
select id, (select max(id) from REVINFO) as REV,0, label,labelKey,lastModification,mandatoryFieldsEnum,overviewFieldType,relatedEntityEnum,relatedFieldSetEnum,visibilityKey
from OverviewFields;

INSERT INTO auditTest.parameter_AUD(id, REV, REVTYPE, active, sortRank, type, value)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, active, sortRank, type, value
FROM  parameter;

INSERT INTO auditTest.presence_form_topic_AUD(id, REV, REVTYPE, approved, deleted, signature, committeeTopic_id, presenceForm_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,approved, deleted, signature, committeeTopic_id, presenceForm_id
FROM  presence_form_topic;

INSERT INTO auditTest.presence_form_AUD(id, REV, REVTYPE, privateEquityTitle, signature, topic, committee_id, nonPermanentMember_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, privateEquityTitle, signature, topic, committee_id, nonPermanentMember_id
FROM  presence_form;

insert into auditTest.process_artifact_definition_AUD (id, REV, REVTYPE, description, isRequired, isSuperAdminsIncludedAsValidators,label, requiredValidations, processStepDefinition_id)
select id,(select max(id) from REVINFO) as REV,0, description, isRequired, isSuperAdminsIncludedAsValidators,label, requiredValidations, processStepDefinition_id
from  process_artifact_definition;

INSERT INTO auditTest.process_definition_AUD(id, REV, REVTYPE, active, description, name, workflow_id)
select id,(select max(id) from REVINFO) as REV,0,active, description, name, workflow_id
from  process_definition;

insert into auditTest.process_instance_reached_artifact_AUD(id,REV, REVTYPE,state, processArtifactDefinition_id, processInstanceReachedStep_id)
select  id,(select max(id) from REVINFO) as REV,0,state, processArtifactDefinition_id, processInstanceReachedStep_id
from  process_instance_reached_artifact;

insert into auditTest.process_instance_reached_check_list_AUD(id,REV, REVTYPE,state, processInstanceReachedStep_id)
select  id,(select max(id) from REVINFO) as REV,0,state, processInstanceReachedStep_id
from  process_instance_reached_check_list;

insert into auditTest.process_instance_reached_fields_form_AUD( id,REV, REVTYPE,state,processInstanceReachedStep_id,processMandatoryFieldsDefinition_id)
select id, (select max(id) from REVINFO) as REV,0 as REVTYPE,state,processInstanceReachedStep_id,processMandatoryFieldsDefinition_id
from  process_instance_reached_fields_form;

insert into auditTest.process_instance_reached_step_AUD(id,REV, REVTYPE, reachedDate, reasonOfRejection, state, processInstance_id, processStepDefinition_id, comment)
select id,(select max(id) from REVINFO) as REV,0,reachedDate, reasonOfRejection, state, processInstance_id, processStepDefinition_id, comment
from  process_instance_reached_step;

INSERT INTO auditTest.process_instance_AUD(id, REV, REVTYPE, state, deal_id, processDefinition_id,dynamicStatusModificationRequest_id)
select id, (select max(id) from REVINFO) as REV,0,state, deal_id, processDefinition_id,dynamicStatusModificationRequest_id
from  process_instance;

insert into auditTest.ProcessMandatoryFieldsForm_AUD( REV, REVTYPE,ProcessMandatoryFieldsDefinition_id,mandatoryFields)
select  (select max(id) from REVINFO) as REV,0 as REVTYPE, ProcessMandatoryFieldsDefinition_id,mandatoryFields
from ProcessMandatoryFieldsForm;

insert into auditTest.process_step_definition_AUD (id, REV, REVTYPE, description, hasArtifacts, label, processStepDefinition_rank, requiredValidation, processDefinition_id, type)
select  id,(select max(id) from REVINFO) as REV,0, description, hasArtifacts, label, processStepDefinition_rank, requiredValidation,processDefinition_id,type
from  process_step_definition;

insert into auditTest.ROLE_DEALS_AUD(REV, REVTYPE,ROLE_ID,DEAL_ID )
select  (select max(id)  from REVINFO) AS REV,0,ROLE_ID,DEAL_ID
from ROLE_DEALS;

insert into auditTest.ROLE_FUNDS_AUD(REV, REVTYPE,ROLE_ID,FUND_ID )
select  (select max(id)  from REVINFO) AS REV,0,ROLE_ID,FUND_ID
from ROLE_FUNDS;

insert into auditTest.ROLE_OFFICES_AUD(REV, REVTYPE,ROLE_ID,OFFICE_ID )
select  (select max(id)  from REVINFO) AS REV,0,ROLE_ID,OFFICE_ID
from ROLE_OFFICES;

insert into auditTest.ROLE_POSITIONS_AUD(REV, REVTYPE,ROLE_ID,POSITION_ID )
select  (select max(id)  from REVINFO) AS REV,0,ROLE_ID,POSITION_ID
from ROLE_POSITIONS;

insert into auditTest.ROLE_STATICROLES_AUD(REV, REVTYPE,ROLE_ID,STATICROLE_ID )
select  (select max(id)  from REVINFO) AS REV,0,ROLE_ID,STATICROLE_ID
from ROLE_STATICROLES;

insert into auditTest.Rates_AUD(id, REV, REVTYPE, active, rate, currency_id, forex_id, sortRank)
SELECT id, (select max(id)  from REVINFO) AS REV,0 as REVTYPE, active, rate, currency_id, forex_id, sortRank
from Rates;

insert into auditTest.receivable_AUD(id,REV, REVTYPE, amount, description, invoiceDate, paid, paymentDate, validated, currency_id, fund_id, type_id, company_id, cashflow_id)
SELECT id,(select max(id) from REVINFO) as REV,0,amount, description, invoiceDate, paid, paymentDate, validated, currency_id, fund_id, type_id, company_id, cashflow_id
from  receivable;

insert into auditTest.Region_AUD(id,REV, REVTYPE, active, name, genericName, sortRank)
SELECT id,(select max(id) from REVINFO) as REV,0,active, name, genericName, sortRank
from Region;

INSERT INTO auditTest.relation_AUD(id,REV, REVTYPE, description, fund_id, name_id, relationOwner_id, role_id, type_id )
select  id,(select max(id)  from REVINFO) AS REV,0, description, fund_id, name_id, relationOwner_id, role_id, type_id
from  relation;

insert into auditTest.risk_rating_AUD(id, REV, REVTYPE, name, currExitLevel_id, entryLevel_id, riskType_id)
select id,(select max(id) from REVINFO) as REV,0,name, currExitLevel_id, entryLevel_id, riskType_id
from  risk_rating;

insert into auditTest.role_based_access_configuration_AUD(id, REV, REVTYPE, operation, relatedConfiguration_id)
select id,(select max(id)  from REVINFO) AS REV,0, operation, relatedConfiguration_id
from  role_based_access_configuration;

INSERT INTO auditTest.spv_AUD(id, REV, REVTYPE, entitySubType, entityType, active, underOurControl, address, creationDate, descriptionSignatureRule, juridiction, legalName, localAdministratorRole, object, shortName, typeOfLicense, shareholdingSpvStats_id)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, entitySubType, entityType, active, underOurControl, address, creationDate, descriptionSignatureRule, juridiction, legalName, localAdministratorRole, object, shortName, typeOfLicense, shareholdingSpvStats_id
from  spv;

insert into auditTest.SPV_AUTHORIZED_SIGNATORIES_AUD(rev,revtype, SPV_ID, AUTHORIZED_SIGNATORIES_ID)
select (select max(id)  from REVINFO) AS REV,0,SPV_ID, AUTHORIZED_SIGNATORIES_ID
from SPV_AUTHORIZED_SIGNATORIES;

insert into auditTest.SPV_DIRECTORS_AUD(rev,revtype, SPV_ID, DIRECTOR_ID)
select (select max(id)  from REVINFO) AS REV,0,SPV_ID, DIRECTOR_ID
from SPV_DIRECTORS;

insert into auditTest.spv__documents_AUD(rev,revtype, spv_id, documents_id)
select (select max(id)  from REVINFO) AS REV,0,spv_id, documents_id
from  spv__documents;

insert into auditTest.SPV_INTERNAL_MANAGERS_AUD(rev,revtype, SPV_ID, MANAGER_ID)
select (select max(id)  from REVINFO) AS REV,0,SPV_ID, MANAGER_ID
from SPV_INTERNAL_MANAGERS;

insert into auditTest.SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS_AUD(rev,revtype, SPV_ID, NAME_SIGNATORIES_ID)
select (select max(id)  from REVINFO) AS REV,0,SPV_ID, NAME_SIGNATORIES_ID
from SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS;

insert into auditTest.Sector_AUD(id,REV, REVTYPE, active, name, genericName, sortRank)
select  id,(select max(id) from REVINFO) as REV,0 as REVTYPE,active, name, genericName, sortRank
from Sector;

insert into auditTest.shareholder_AUD(id, REV, REVTYPE, capTable_id, shareholderDetails_id, spv_id)
select id, (select max(id) from REVINFO) as REV,0, capTable_id, shareholderDetails_id, spv_id
from  shareholder;

insert into auditTest.shareholding_event_header_AUD(id, REV, REVTYPE, conversionPrice, sharesIssued, splitCoefficient, transferAmount, transferFrom_id, transferTo_id)
select id, (select max(id) from REVINFO) as REV,0,conversionPrice, sharesIssued, splitCoefficient, transferAmount, transferFrom_id, transferTo_id
from  shareholding_event_header;

insert into auditTest.shareholding_event_AUD(id, REV, REVTYPE, amount, capitalStock, date, description, eventType, label, newShareIssued, postInvestmentValuation, postSharePrice, postTotalShares, preInvestmentValuation, preSharePrice, preTotalShares, totalShares, capTable_id, header_id, spv_id)
select id, (select max(id) from REVINFO) as REV,0, amount, capitalStock, date, description, eventType, label, newShareIssued, postInvestmentValuation, postSharePrice, postTotalShares, preInvestmentValuation, preSharePrice, preTotalShares, totalShares, capTable_id, header_id, spv_id
from  shareholding_event;

insert into auditTest.shareholding_record_AUD(id, REV, REVTYPE, numberOfShares, sharesPercentage, shareholder_id, shareholdingEvent_id)
select  id, (select max(id) from REVINFO) as REV,0,numberOfShares, sharesPercentage, shareholder_id, shareholdingEvent_id
from  shareholding_record;

insert into auditTest.shareholding_spv_stats_AUD(id, REV, REVTYPE, nominalValue, remainingNumberOfshares, shareCapital, totalNbOfShares)
SELECT id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, nominalValue, remainingNumberOfshares, shareCapital, totalNbOfShares
FROM  shareholding_spv_stats;

INSERT INTO auditTest.shareholding_spv_AUD(id, REV, REVTYPE, comment, date, description, expected, hold, sharesCount, shareholder_id, spv_id, type_id)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, comment, date, description, expected, hold, sharesCount, shareholder_id, spv_id, type_id
from  shareholding_spv;

insert into auditTest.shareholding_spv_AUD(id, REV, REVTYPE, comment, date, description, expected, hold, sharesCount, shareholder_id, spv_id, type_id)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, comment, date, description, expected, hold, sharesCount, shareholder_id, spv_id, type_id
from  shareholding_spv;

insert into auditTest.shareholding_AUD(id, REV, REVTYPE, date,description,hold,sharesCount,company_id,type_id,comment,expected,shareholder_id)
SELECT id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, date,description,hold,sharesCount,company_id,type_id,comment,expected,shareholder_id
from  shareholding;

INSERT INTO auditTest.signature_AUD(id, REV, REVTYPE, approved, comments, privateEquityTitle, signature, voting, committee_id, executiveCommitteeTitle_id, permanentMember_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,approved, comments, privateEquityTitle, signature, voting, committee_id, executiveCommitteeTitle_id, permanentMember_id
FROM  signature;

insert into auditTest.site_location_AUD (id,REV, REVTYPE,kmFromCapital, siteLocation)
select id,(select max(id) from REVINFO) as REV,0, kmFromCapital, siteLocation
from  site_location;

INSERT INTO auditTest.specific_metric_meta_AUD(id, REV, REVTYPE, categoryParam_id, metricSection_id, specificTemplate_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,categoryParam_id, metricSection_id, specificTemplate_id
FROM  specific_metric_meta;

insert into auditTest.status_group_AUD(id, REV, REVTYPE,creationDate)
select id,(select max(id) from REVINFO)as REV,0, creationDate
from  status_group;

insert into auditTest.StatusGroup_Status_AUD (REV, REVTYPE,status_group_id, status_id)
select (select max(id) from REVINFO)as REV,0,status_group_id, status_id
from StatusGroup_Status;

INSERT INTO auditTest.status_modification_request_AUD(id, REV, REVTYPE, date, requestedStatus, validated, applicant_id, checkList_id, deal_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,date, requestedStatus, validated, applicant_id, checkList_id, deal_id
FROM  status_modification_request;

INSERT Into auditTest.status_AUD (id, REV, REVTYPE,label, status_rank, ORIGINAL_STATUS_ID, color)
select id,(select max(id)  from REVINFO) AS REV,0,label, status_rank, ORIGINAL_STATUS_ID, color
FROM  status;

insert into auditTest.SubIndustry_AUD(id,REV, REVTYPE, active, name, industry_id, genericName, sortRank)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE, active, name, industry_id, genericName, sortRank
from SubIndustry;

insert into auditTest.SubRegion_AUD(id,REV, REVTYPE, active, genericName, sortRank, region_id)
SELECT id,(select max(id) from REVINFO) as REV,0,active, genericName, sortRank, region_id
from SubRegion;

INSERT INTO auditTest.submitted_form_AUD(id, REV, REVTYPE,submitted_at,updated_at)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,submitted_at,updated_at
from  submitted_form;

insert into auditTest.synonym_parameter_AUD(id, REV, REVTYPE, active, sortRank, type, value, synonym)
select id,(select max(id) from REVINFO) as REV,0, active, sortRank, type, value, synonym
from  synonym_parameter;

insert into auditTest.tag_AUD(id,REV, REVTYPE, entityType,value,entitySubType)
SELECT id,(select max(id) from REVINFO) as REV,0,entityType,value,entitySubType
from  tag;

INSERT INTO auditTest.task_AUD(id, REV, REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, archived, creationDate, deadline, delegated, description, specificType, status, subject, createdBy_id
FROM  task;

INSERT INTO auditTest.team_definition_AUD ( id, REV, REVTYPE,creationDate, relatedTo)
select id,(select max(id)  from REVINFO) AS REV,0,creationDate, relatedTo
from  team_definition;

insert into auditTest.team_group_AUD(id, REV, REVTYPE, label)
select id,(select max(id) from REVINFO)as REV,0,label
from  team_group;

insert into auditTest.TeamGroup_TeamMember_AUD(REV, REVTYPE,TEAM_GROUP_ID,TEAM_MEMBER_ID )
select  (select max(id)  from REVINFO) AS REV,0,TEAM_GROUP_ID,TEAM_MEMBER_ID
from TeamGroup_TeamMember;

insert into auditTest.team_member_instance_AUD(id, REV, REVTYPE, active, concreteUserGhost, AI_USER_ID, DYNAMIC_DEAL_TEAM_ID, DYNAMIC_FUND_TEAM_ID, TEAM_MEMBER_ID)
select id,(select max(id)  from REVINFO)as REV,0 as REVTYPE, active, concreteUserGhost, AI_USER_ID, DYNAMIC_DEAL_TEAM_ID, DYNAMIC_FUND_TEAM_ID, TEAM_MEMBER_ID
from  team_member_instance;

INSERT INTO auditTest.team_member_AUD(id, REV, REVTYPE, boardMember, investmentTeamMember, label, type)
select  id,(select max(id)  from REVINFO)as REV,0 as REVTYPE, boardMember, investmentTeamMember, label, type
from  team_member;

INSERT INTO auditTest.template_data_AUD(id, REV, REVTYPE, submission, submissionTime, templateInstance_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,submission, submissionTime, templateInstance_id
FROM  template_data;

INSERT INTO auditTest.template_instance_matching_AUD(id, REV, REVTYPE, firstTemplate_id, secondTemplate_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,firstTemplate_id, secondTemplate_id
FROM  template_instance_matching;

INSERT INTO auditTest.template_instance_AUD(id, REV, REVTYPE, creationTime, representation, template_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE, creationTime, representation, template_id
FROM  template_instance;

INSERT INTO auditTest.template_AUD(id, REV, REVTYPE, creationTime, description, displayMode, name, categoryParam_id, specificMetricMeta_id)
select id, (select max(id) from REVINFO) AS REV,0 as REVTYPE,creationTime, description, displayMode, name, categoryParam_id, specificMetricMeta_id
FROM  template;

insert into auditTest.transition_item_AUD (id,REV, REVTYPE, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID, processDefinition_id)
Select  id,(select max(id) from REVINFO)as REV,0,CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID, processDefinition_id
from  transition_item;

insert into auditTest.transition_snapshot_AUD(id, REV, REVTYPE, creationDate, STATUS_GROUP_ID)
select id,(select max(id) from REVINFO)as REV,0, creationDate, STATUS_GROUP_ID
from  transition_snapshot;

insert into auditTest.USER_PROFILE_TEAM_MEMBER_AUD(REV, REVTYPE,USER_PROFILE_ID,TEAM_MEMBER_ID )
select  (select max(id)  from REVINFO) AS REV,0,USER_PROFILE_ID,TEAM_MEMBER_ID
from USER_PROFILE_TEAM_MEMBER;

insert into auditTest.user_profile_AUD ( id,REV, REVTYPE,description, name)
select id,(select max(id) from REVINFO) as REV,0,description, name
from  user_profile;

INSERT INTO auditTest.valuation_history_AUD (id, REV, REVTYPE, calculationDate, distributed, dpi, fairValue, grossIrr, netIrr, netIrrAfterCarried, otherAssets, otherLiabilities, paidIn, residualValue, rvpi, totalCommitted, totalValue, tvpi, fund_id, additionalCommitmentToPortfolioCompanies, additionalPlannedForFollowOnInvestments, contignementLiabilities, investedInPortfolioCompanies, navAL, navPTF, netCapitalContributed, netOperatingExpenses, realizedPortfolioGainsLosses, remainingAvailbleForDrowdown, totalInvestedInPortfolioCompanies, unrealizedPortfolioGainsLosses)
select id,(select max(id)  from REVINFO) AS REV,0,  calculationDate, distributed, dpi, fairValue, grossIrr, netIrr, netIrrAfterCarried, otherAssets, otherLiabilities, paidIn, residualValue, rvpi, totalCommitted, totalValue, tvpi, fund_id, additionalCommitmentToPortfolioCompanies, additionalPlannedForFollowOnInvestments, contignementLiabilities, investedInPortfolioCompanies, navAL, navPTF, netCapitalContributed, netOperatingExpenses, realizedPortfolioGainsLosses, remainingAvailbleForDrowdown, totalInvestedInPortfolioCompanies, unrealizedPortfolioGainsLosses
from  valuation_history;

INSERT INTO auditTest.vehicle_AUD( id,REV, REVTYPE, name, type_id,investor_id,creationDate)
select id, (select max(id) from REVINFO) AS REV,0 AS REVTYPE,  name, type_id,investor_id,creationDate
FROM  vehicle;

insert into auditTest.visit_AUD(id, REV, REVTYPE, date, dueDilMon, visitQues)
select  id,(select max(id) from REVINFO) as REV,0,date, dueDilMon, visitQues
from  visit;

insert into auditTest.workflow_definition_AUD(id,REV, REVTYPE, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID, CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID, TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id)
SELECT id,(select max(id) from REVINFO)as REV,0, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID, CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID, TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id
from  workflow_definition;

insert into auditTest.WorkflowDefinition_Cashflow_Status_AUD(REV, REVTYPE, WORKFLOWDEF_ID,STATUS_ID)
select  (select max(id) from REVINFO) as REV,0 as REVTYPE, WORKFLOWDEF_ID,STATUS_ID
from WorkflowDefinition_Cashflow_Status;

INSERT INTO auditTest.workflow_instance_AUD (id, REV, REVTYPE, STATUS_ID)
select id, (select max(id) from REVINFO) as REV,0,STATUS_ID
from  workflow_instance;

INSERT Into auditTest.ai_users_AUD (id, REV, REVTYPE, entityType, creationDate, disabled, email, enabled, firstName, lastName, locked, login,
                                    nbFailed, password, timeFailed, image_id, type, company_id,
                                    investor_id, entitySubType, mustChangedPassword, backOffice, position_id,
                                    superAdmin, office_id, language, TemporaryAccess, TemporaryAccessEndDate, accountStatus, lastActivity, passwordStatus)
select id,(select max(id)  from REVINFO) AS REV,0,entityType, creationDate, disabled, email, enabled, firstName, lastName, locked, login,
       nbFailed, password, timeFailed, image_id, type, company_id,
       investor_id, entitySubType, mustChangedPassword, backOffice, position_id, superAdmin,
       office_id, language, TemporaryAccess, TemporaryAccessEndDate, accountStatus, lastActivity, passwordStatus
FROM ai_users;

insert into  auditTest.ai_users__roles_AUD(REV, REVTYPE,ai_users_id, roles_id)
select (select max(id) from REVINFO) as REV,0,ai_users_id, roles_id
from  ai_users__roles;

INSERT INTO auditTest.custom_field_AUD(id, REV, REVTYPE, fieldName,fieldOrder,description,fieldType, required,parent_fieldset_id,relatedOverviewField_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, fieldName,fieldOrder,description,fieldType, required,parent_fieldset_id,relatedOverviewField_id
from custom_field;

INSERT INTO auditTest.custom_field_set_AUD(id, REV, REVTYPE, fieldsetName,fieldsetOrder,htmlId,staticFieldset,customForm_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE, fieldsetName,fieldsetOrder,htmlId,staticFieldset,customForm_id
from custom_field_set;

INSERT INTO auditTest.field_option_AUD(id, REV, REVTYPE, optionName,optionOrder,parent_field_id)
select id,(select max(id)  from REVINFO) as REV,0 as REVTYPE,optionName,optionOrder,parent_field_id
from field_option;

INSERT INTO auditTest.field_searchableEntity_AUD( REV, REVTYPE,field_id,relatedTo)
select (select max(id)  from REVINFO) as REV,0 as REVTYPE,field_id,relatedTo
from field_searchableEntity;

INSERT INTO auditTest.operations_AUD(id, REV, REVTYPE, operation)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, operation
FROM operations;

INSERT INTO auditTest.roles_AUD(id, REV, REVTYPE, creationDate, disabled, role, roleType)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, creationDate, disabled, role, roleType
FROM roles;

insert into auditTest.roles__operations_AUD (REV, REVTYPE, roles_id, operations_id)
select (select max(id) from REVINFO) as REV,0,roles_id, operations_id
from  roles__operations;

INSERT INTO auditTest.privilege_AUD(id, REV, REVTYPE, level)
select id, (select max(id) from REVINFO) as REV, 0 as REVTYPE, level
from  privilege;

INSERT INTO auditTest.module_AUD(id, REV, REVTYPE, name, ownerPrivilege_id, publicPrivilege_id)
select id, (select max(id) from REVINFO) as REV, 0 as REVTYPE, name, ownerPrivilege_id, publicPrivilege_id
from  module;

INSERT INTO auditTest.sharing_rule_AUD(id, REV, REVTYPE, description, name, entity_rule_id, module_id, privilege_id, user_rule_id)
select id, (select max(id) from REVINFO) as REV, 0 as REVTYPE, description, name, entity_rule_id, module_id, privilege_id, user_rule_id
from  sharing_rule;

insert into auditTest.instrument_info_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  instrument_info;

insert into auditTest.preference_AUD(id, REV, REVTYPE, comments, otherPreferences, preferentialDividends, preferentialLiquidity)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, comments, otherPreferences, preferentialDividends, preferentialLiquidity
FROM  preference;

insert into auditTest.participatory_AUD(id, REV, REVTYPE, comments, formula, indicator, period)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, comments, formula, indicator, period
FROM  participatory;

insert into auditTest.convertible_AUD(id, REV, REVTYPE, comments, convertibilityFormula, convertibilityPeriod, convertibilityTo)
select id,(select max(id)  from REVINFO) AS REV,0 as REVTYPE, comments, convertibilityFormula, convertibilityPeriod, convertibilityTo
FROM  convertible;

insert into auditTest.action_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  action_instrument;

insert into auditTest.bond_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  bond_instrument;

insert into auditTest.grant_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  grant_instrument;

insert into auditTest.obligation_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  obligation_instrument;

insert into auditTest.loan_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  loan_instrument;

insert into auditTest.invest_vehicle_action_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  invest_vehicle_action_instrument;

insert into auditTest.off_balance_sheet_instrument_AUD(id,REV, REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, name, currency_id, company_id, companyCurrency_id, instrumentType, shortCode, issueDate, comment, convertible_id,participatory_id,preference_id
from  off_balance_sheet_instrument;

insert into auditTest.instrument_term_AUD(id,REV, REVTYPE, comments, instrumentClass, nominalValue, ranking, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, comments, instrumentClass, nominalValue, ranking, instrumentInfo_id
from  instrument_term;

insert into auditTest.grant_characteristics_AUD(id,REV, REVTYPE, comments, fromDate, instalment, milestones, toDate, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, comments, fromDate, instalment, milestones, toDate, instrumentInfo_id
from  grant_characteristics;

insert into auditTest.conversion_terms_AUD(id,REV, REVTYPE, comments, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, comments, instrumentInfo_id
from  conversion_terms;

insert into auditTest.conversion_terms__terms_AUD(REV, REVTYPE, conversion_terms_id, terms)
select (select max(id) from REVINFO) as REV,0 AS REVTYPE, conversion_terms_id, terms
from  conversion_terms__terms;

insert into auditTest.invest_vehicle_voting_right_AUD(id,REV, REVTYPE, Other, standardVotingRightPerUnit, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, Other, standardVotingRightPerUnit, instrumentInfo_id
from  invest_vehicle_voting_right;

insert into auditTest.nominal_value_AUD(id,REV, REVTYPE, comments, fromDate, nominalValue, toDate, valueShare, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, comments, fromDate, nominalValue, toDate, valueShare, instrumentInfo_id
from  nominal_value;

insert into auditTest.other_info_AUD(id,REV, REVTYPE, description, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, description, instrumentInfo_id
from  other_info;

insert into auditTest.repayment_date_AUD(id,REV, REVTYPE, KPI, amortizationType, comments, toDate, fromDate, gracePeriodFromDate, gracePeriodToDate, periodicityEnum, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, KPI, amortizationType, comments, toDate, fromDate, gracePeriodFromDate, gracePeriodToDate, periodicityEnum, instrumentInfo_id
from  repayment_date;

insert into auditTest.voting_right_AUD(id,REV, REVTYPE, fromDate, toDate, votingRightPerShare, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, fromDate, toDate, votingRightPerShare, instrumentInfo_id
from  voting_right;

insert into auditTest.instrument_option_AUD(id,REV, REVTYPE, fromDate, toDate, calculationFormula, issuer, optionType, optionCounterParty_id, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE,fromDate, toDate, calculationFormula, issuer, optionType, optionCounterParty_id, instrumentInfo_id
from  instrument_option;

insert into auditTest.interest_due_date_AUD(id,REV, REVTYPE, comments, fromDate, toDate, periodicity, rate, rateType, instrumentInfo_id)
select id,(select max(id) from REVINFO) as REV,0 AS REVTYPE, comments, fromDate, toDate, periodicity, rate, rateType, instrumentInfo_id
from  interest_due_date;

INSERT INTO auditTest.password_policy_settings_AUD(id, REV, REVTYPE, enableAccountLocking, enablePasswordExpiration, expirationDays, failedLoginAttempts, lastPasswordsNotReusedCount, lockoutDurationMinutes, minLength, passwordChangeOnFirstUse, preventOldPasswordsReuse, requireLowercase,requireNumbers, requireSpecialCharacters, requireUppercase)
select id,(select max(id) from REVINFO) as REV,0 as REVTYPE, enableAccountLocking, enablePasswordExpiration, expirationDays, failedLoginAttempts, lastPasswordsNotReusedCount, lockoutDurationMinutes, minLength, passwordChangeOnFirstUse, preventOldPasswordsReuse, requireLowercase,requireNumbers, requireSpecialCharacters, requireUppercase
from  password_policy_settings;

INSERT INTO auditTest.position_AUD(
    fundCashflow_id, REV, REVTYPE, amountCalled_CC, amountCalled_FC, amountCalled_IC,
    amountCalledNotDisbursed_CC, amountCalledNotDisbursed_FC, amountCalledNotDisbursed_IC,
    amountDisbursed_CC, amountDisbursed_FC, amountDisbursed_IC, attendanceTokensDue,
    attendanceTokensReceivable, attendanceTokensReceived, callInvestmentDifference,
    capitalizedInterest, cash, cost, dividendsDue, dividendsReceivable, dividendsReceived,
    engagement, fees, hardAmountCommitted_CC, hardAmountCommitted_FC, hardAmountCommitted_IC,
    hardCommittedNotDisbursed_CC, hardCommittedNotDisbursed_FC, hardCommittedNotDisbursed_IC,
    hardCommittedUncalled_CC, hardCommittedUncalled_FC, hardCommittedUncalled_IC, investedAmount,
    lastModification, netInterestsDue, netInterestsInvoiced, netInterestsPaid, nominalAcquired_CC,
    nominalAcquired_FC, nominalAcquired_IC, nominalAmountCeded_CC, nominalAmountCeded_FC,
    nominalAmountCeded_IC, offBalanceCommitment, principalDue, principalInvoiced, principalPaid,
    quantityDisbursed, realizedGain, remainingQuantityT1, remainingQuantityT2, remainingQuantityT3,
    residualCommitmentAmount, salePVDue, salePVReceivable, salePVReceived, signedAmount,
    simpleInterest, softAmountCommitted_CC, softAmountCommitted_FC, softAmountCommitted_IC,
    softCommittedUncalled_CC, softCommittedUncalled_FC, softCommittedUncalled_IC, subscriptionPremium,
    totalAcquiredQuantity, totalAcquisitionFees_CC, totalAcquisitionFees_FC, totalAcquisitionFees_IC,
    totalAmountCeded_CC, totalAmountCeded_FC, totalAmountCeded_IC, totalAmountDue, totalAmountPaid_CC,
    totalAmountPaid_FC, totalAmountPaid_IC, totalAmountSold_CC, totalAmountSold_FC, totalAmountSold_IC,
    totalNominalRemaining_CC, totalNominalRemaining_FC, totalNominalRemaining_IC, totalQuantityCommitted,
    totalQuantityHeld, totalQuantitySold, totalRemainingQuantity, totalRevenuesRealized, totalRevenuesReceivable,
    totalTransferCosts_CC, totalTransferCosts_FC, totalTransferCosts_IC, transactionFeeDue, transactionFeeReceivable,
    transactionFeeReceived, transactionFeesDue, transactionFeesInvoiced, transactionFeesPaid, unrealizedGain, valuation)
SELECT
    fundCashflow_id, (SELECT MAX(id) FROM REVINFO) AS REV, 0 AS REVTYPE,
    amountCalled_CC, amountCalled_FC, amountCalled_IC, amountCalledNotDisbursed_CC,
    amountCalledNotDisbursed_FC, amountCalledNotDisbursed_IC, amountDisbursed_CC, amountDisbursed_FC,
    amountDisbursed_IC, attendanceTokensDue, attendanceTokensReceivable, attendanceTokensReceived,
    callInvestmentDifference, capitalizedInterest, cash, cost, dividendsDue, dividendsReceivable,
    dividendsReceived, engagement, fees, hardAmountCommitted_CC, hardAmountCommitted_FC, hardAmountCommitted_IC,
    hardCommittedNotDisbursed_CC, hardCommittedNotDisbursed_FC, hardCommittedNotDisbursed_IC,
    hardCommittedUncalled_CC, hardCommittedUncalled_FC, hardCommittedUncalled_IC, investedAmount, lastModification,
    netInterestsDue, netInterestsInvoiced, netInterestsPaid, nominalAcquired_CC, nominalAcquired_FC,
    nominalAcquired_IC, nominalAmountCeded_CC, nominalAmountCeded_FC, nominalAmountCeded_IC, offBalanceCommitment,
    principalDue, principalInvoiced, principalPaid, quantityDisbursed, realizedGain, remainingQuantityT1,
    remainingQuantityT2, remainingQuantityT3, residualCommitmentAmount, salePVDue, salePVReceivable, salePVReceived,
    signedAmount, simpleInterest, softAmountCommitted_CC, softAmountCommitted_FC, softAmountCommitted_IC,
    softCommittedUncalled_CC, softCommittedUncalled_FC, softCommittedUncalled_IC, subscriptionPremium,
    totalAcquiredQuantity, totalAcquisitionFees_CC, totalAcquisitionFees_FC, totalAcquisitionFees_IC,
    totalAmountCeded_CC, totalAmountCeded_FC, totalAmountCeded_IC, totalAmountDue, totalAmountPaid_CC,
    totalAmountPaid_FC, totalAmountPaid_IC, totalAmountSold_CC, totalAmountSold_FC, totalAmountSold_IC,
    totalNominalRemaining_CC, totalNominalRemaining_FC, totalNominalRemaining_IC, totalQuantityCommitted,
    totalQuantityHeld, totalQuantitySold, totalRemainingQuantity, totalRevenuesRealized, totalRevenuesReceivable,
    totalTransferCosts_CC, totalTransferCosts_FC, totalTransferCosts_IC, transactionFeeDue, transactionFeeReceivable,
    transactionFeeReceived, transactionFeesDue, transactionFeesInvoiced, transactionFeesPaid, unrealizedGain, valuation
FROM  position;

INSERT INTO auditTest.position_fields_AUD(id, REV, REVTYPE, label, labelKey, visibilityKey)
SELECT id, (SELECT MAX(id) FROM REVINFO) AS REV, 0 AS REVTYPE, label, labelKey, visibilityKey
FROM  position_fields;

INSERT INTO auditTest.position_fields_transaction_config_AUD(id, REV, REVTYPE, transactionNature_id)
SELECT id, (SELECT MAX(id) FROM REVINFO) AS REV, 0 AS REVTYPE, transactionNature_id
FROM  position_fields_transaction_config;

INSERT INTO auditTest.cashflow_position_fields_link_AUD(id, REV, REVTYPE, positionFormulaEnum, positionLinkTypeEnum, cashflowField_id, positionField_id)
SELECT id, (SELECT MAX(id) FROM REVINFO) AS REV, 0 AS REVTYPE, positionFormulaEnum, positionLinkTypeEnum, cashflowField_id, positionField_id
FROM  cashflow_position_fields_link;