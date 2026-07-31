SET @schema = DATABASE();

/* ===== UPPERCASE TABLES ===== */

-- Activity
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Activity'),
'ALTER TABLE Activity MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- AfricinvestEntityRuleAlertNotification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='AfricinvestEntityRuleAlertNotification'),
'ALTER TABLE AfricinvestEntityRuleAlertNotification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- AlertNotification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='AlertNotification'),
'ALTER TABLE AlertNotification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ChatEntity
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ChatEntity'),
'ALTER TABLE ChatEntity MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ChecklistTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ChecklistTask'),
'ALTER TABLE ChecklistTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ContactEmail
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ContactEmail'),
'ALTER TABLE ContactEmail MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DealRuleAlertNotification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DealRuleAlertNotification'),
'ALTER TABLE DealRuleAlertNotification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskDispatch
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskDispatch'),
'ALTER TABLE DeliverableTaskDispatch MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskInstance
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskInstance'),
'ALTER TABLE DeliverableTaskInstance MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskInstanceValidation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskInstanceValidation'),
'ALTER TABLE DeliverableTaskInstanceValidation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DynamicMoreInformationRequest
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DynamicMoreInformationRequest'),
'ALTER TABLE DynamicMoreInformationRequest MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DynamicValidationRequest
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DynamicValidationRequest'),
'ALTER TABLE DynamicValidationRequest MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ExpenseTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ExpenseTask'),
'ALTER TABLE ExpenseTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ExternalEvent
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ExternalEvent'),
'ALTER TABLE ExternalEvent MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- FillFieldsFormTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='FillFieldsFormTask'),
'ALTER TABLE FillFieldsFormTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- GrantTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='GrantTask'),
'ALTER TABLE GrantTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- MailJob
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='MailJob'),
'ALTER TABLE MailJob MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ManualAlertNotification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ManualAlertNotification'),
'ALTER TABLE ManualAlertNotification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ManualReceivableNotification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ManualReceivableNotification'),
'ALTER TABLE ManualReceivableNotification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ManualTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ManualTask'),
'ALTER TABLE ManualTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Meeting
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Meeting'),
'ALTER TABLE Meeting MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- MissionTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='MissionTask'),
'ALTER TABLE MissionTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Notice
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Notice'),
'ALTER TABLE Notice MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Task'),
'ALTER TABLE Task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- TaskOpportunityEvaluation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='TaskOpportunityEvaluation'),
'ALTER TABLE TaskOpportunityEvaluation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- TaskOpportunityValidation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='TaskOpportunityValidation'),
'ALTER TABLE TaskOpportunityValidation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- UpdateDocumentRequest
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='UpdateDocumentRequest'),
'ALTER TABLE UpdateDocumentRequest MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- UpdateTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='UpdateTask'),
'ALTER TABLE UpdateTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- UploadArtifactTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='UploadArtifactTask'),
'ALTER TABLE UploadArtifactTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationArtifactTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationArtifactTask'),
'ALTER TABLE ValidationArtifactTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationChecklistTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationChecklistTask'),
'ALTER TABLE ValidationChecklistTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationFieldsFormTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationFieldsFormTask'),
'ALTER TABLE ValidationFieldsFormTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationStepTask
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationStepTask'),
'ALTER TABLE ValidationStepTask MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

/* ===== LOWERCASE TABLES ===== */

-- activity
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='activity'),
'ALTER TABLE activity MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- africinvest_entity_rule_alert_notification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='africinvest_entity_rule_alert_notification'),
'ALTER TABLE africinvest_entity_rule_alert_notification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- alert_notification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='alert_notification'),
'ALTER TABLE alert_notification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- chat_entity
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='chat_entity'),
'ALTER TABLE chat_entity MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- checklist_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='checklist_task'),
'ALTER TABLE checklist_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- contact_email
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='contact_email'),
'ALTER TABLE contact_email MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deal_rule_alert_notification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deal_rule_alert_notification'),
'ALTER TABLE deal_rule_alert_notification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_dispatch
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_dispatch'),
'ALTER TABLE deliverable_task_dispatch MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_instance
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_instance'),
'ALTER TABLE deliverable_task_instance MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_instance_validation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_instance_validation'),
'ALTER TABLE deliverable_task_instance_validation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- dynamic_more_information_request
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='dynamic_more_information_request'),
'ALTER TABLE dynamic_more_information_request MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- dynamic_validation_request
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='dynamic_validation_request'),
'ALTER TABLE dynamic_validation_request MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- expense_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='expense_task'),
'ALTER TABLE expense_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- external_event
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='external_event'),
'ALTER TABLE external_event MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- fill_fields_form_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='fill_fields_form_task'),
'ALTER TABLE fill_fields_form_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- grant_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='grant_task'),
'ALTER TABLE grant_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- mail_job
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='mail_job'),
'ALTER TABLE mail_job MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- manual_alert_notification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='manual_alert_notification'),
'ALTER TABLE manual_alert_notification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- manual_receivable_notification
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='manual_receivable_notification'),
'ALTER TABLE manual_receivable_notification MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- manual_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='manual_task'),
'ALTER TABLE manual_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- meeting
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='meeting'),
'ALTER TABLE meeting MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- mission_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='mission_task'),
'ALTER TABLE mission_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- notice
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='notice'),
'ALTER TABLE notice MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='task'),
'ALTER TABLE task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- task_opportunity_evaluation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='task_opportunity_evaluation'),
'ALTER TABLE task_opportunity_evaluation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- task_opportunity_validation
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='task_opportunity_validation'),
'ALTER TABLE task_opportunity_validation MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- update_document_request
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='update_document_request'),
'ALTER TABLE update_document_request MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- update_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='update_task'),
'ALTER TABLE update_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- upload_artifact_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='upload_artifact_task'),
'ALTER TABLE upload_artifact_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_artifact_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_artifact_task'),
'ALTER TABLE validation_artifact_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_checklist_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_checklist_task'),
'ALTER TABLE validation_checklist_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_fields_form_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_fields_form_task'),
'ALTER TABLE validation_fields_form_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_step_task
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_step_task'),
'ALTER TABLE validation_step_task MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;