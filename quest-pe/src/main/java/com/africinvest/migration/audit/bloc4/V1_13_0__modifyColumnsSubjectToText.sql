SET @schema = DATABASE();

/* ===== UPPERCASE _AUD TABLES ===== */

-- Activity_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Activity_AUD'),
'ALTER TABLE Activity_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ChecklistTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ChecklistTask_AUD'),
'ALTER TABLE ChecklistTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskDispatch_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskDispatch_AUD'),
'ALTER TABLE DeliverableTaskDispatch_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskInstanceValidation_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskInstanceValidation_AUD'),
'ALTER TABLE DeliverableTaskInstanceValidation_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- DeliverableTaskInstance_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='DeliverableTaskInstance_AUD'),
'ALTER TABLE DeliverableTaskInstance_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ExternalEvent_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ExternalEvent_AUD'),
'ALTER TABLE ExternalEvent_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- FillFieldsFormTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='FillFieldsFormTask_AUD'),
'ALTER TABLE FillFieldsFormTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ManualTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ManualTask_AUD'),
'ALTER TABLE ManualTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Meeting_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Meeting_AUD'),
'ALTER TABLE Meeting_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Notice_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Notice_AUD'),
'ALTER TABLE Notice_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='Task_AUD'),
'ALTER TABLE Task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- UpdateDocumentRequest_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='UpdateDocumentRequest_AUD'),
'ALTER TABLE UpdateDocumentRequest_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- UploadArtifactTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='UploadArtifactTask_AUD'),
'ALTER TABLE UploadArtifactTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationArtifactTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationArtifactTask_AUD'),
'ALTER TABLE ValidationArtifactTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationChecklistTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationChecklistTask_AUD'),
'ALTER TABLE ValidationChecklistTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationFieldsFormTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationFieldsFormTask_AUD'),
'ALTER TABLE ValidationFieldsFormTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ValidationStepTask_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='ValidationStepTask_AUD'),
'ALTER TABLE ValidationStepTask_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


/* ===== LOWERCASE _AUD TABLES ===== */

-- activity_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='activity_AUD'),
'ALTER TABLE activity_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- checklist_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='checklist_task_AUD'),
'ALTER TABLE checklist_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_dispatch_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_dispatch_AUD'),
'ALTER TABLE deliverable_task_dispatch_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_instance_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_instance_AUD'),
'ALTER TABLE deliverable_task_instance_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- deliverable_task_instance_validation_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='deliverable_task_instance_validation_AUD'),
'ALTER TABLE deliverable_task_instance_validation_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- external_event_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='external_event_AUD'),
'ALTER TABLE external_event_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- fill_fields_form_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='fill_fields_form_task_AUD'),
'ALTER TABLE fill_fields_form_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- manual_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='manual_task_AUD'),
'ALTER TABLE manual_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- meeting_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='meeting_AUD'),
'ALTER TABLE meeting_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- notice_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='notice_AUD'),
'ALTER TABLE notice_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='task_AUD'),
'ALTER TABLE task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- update_document_request_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='update_document_request_AUD'),
'ALTER TABLE update_document_request_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- upload_artifact_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='upload_artifact_task_AUD'),
'ALTER TABLE upload_artifact_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_artifact_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_artifact_task_AUD'),
'ALTER TABLE validation_artifact_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_checklist_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_checklist_task_AUD'),
'ALTER TABLE validation_checklist_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_fields_form_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_fields_form_task_AUD'),
'ALTER TABLE validation_fields_form_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- validation_step_task_AUD
SET @sql := (SELECT IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=@schema AND table_name='validation_step_task_AUD'),
'ALTER TABLE validation_step_task_AUD MODIFY subject TEXT NULL','SELECT 1'));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;