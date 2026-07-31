/*INSERT STATUSES
*/
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (141, 'In Portfolio', 1, NULL, NULL, 5, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (142, 'Dead', 3, NULL, NULL, 8, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (143, 'Exited', 2, NULL, NULL, 6, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (144, 'Identification', 1, NULL, NULL, NULL, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (145, 'Preliminary Assessment', 2, NULL, NULL, NULL, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (146, 'Due Diligence', 3, NULL, NULL, NULL, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (147, 'Signing', 4, NULL, NULL, NULL, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (148, 'In Portfolio', 5, 141, NULL, 5, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (149, 'Exited', 6, 143, NULL, 6, true);
INSERT INTO Status(id, label, status_rank, ORIGINAL_STATUS_ID, color, relatedConcreteStatus, deletable)
VALUES (150, 'Dead', 7, 142, NULL, 8, true);

/*INSERT STATUS GROUPS
*/
INSERT INTO StatusGroup(id, creationDate)
VALUES (55, '2023-09-25 07:48:52.0');
INSERT INTO StatusGroup(id, creationDate)
VALUES (56, '2023-09-25 07:48:52.0');
INSERT INTO StatusGroup(id, creationDate)
VALUES (57, '2023-09-25 07:50:18.0');
INSERT INTO StatusGroup(id, creationDate)
VALUES (58, '2023-09-25 07:50:58.0');
INSERT INTO StatusGroup(id, creationDate)
VALUES (59, '2023-09-25 08:29:13.0');
INSERT INTO StatusGroup(id, creationDate)
VALUES (60, '2023-09-25 08:31:21.0');

/*INSERT StatusGroup_Status
*/
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (55, 141);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (55, 142);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (55, 143);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (56, 141);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (56, 143);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (56, 142);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 144);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 145);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 146);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 147);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 148);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 149);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (57, 150);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 144);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 145);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 146);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 147);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 148);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 149);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (58, 150);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 144);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 145);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 146);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 147);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 148);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 149);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (59, 150);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 144);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 145);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 146);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 147);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 148);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 149);
INSERT INTO StatusGroup_Status(STATUS_GROUP_ID, STATUS_ID)
VALUES (60, 150);


/*INSERT COMPANY-STATUS-CONFIG
*/
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (189, 'IDENTIFIED', NULL);
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (190, 'PIPELINE', 'ALL');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (191, 'IN_PORTFOLIO', 'ONE');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (192, 'EXITED', 'ALL');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (193, 'IDENTIFIED', NULL);
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (194, 'PIPELINE', 'ALL');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (195, 'IN_PORTFOLIO', 'ONE');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (196, 'EXITED', 'ALL');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (197, 'IDENTIFIED', NULL);
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (198, 'PIPELINE', 'ALL');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (199, 'IN_PORTFOLIO', 'ONE');
INSERT INTO CompanyStatusConfig(id, companyStatus, dealCardinality)
VALUES (200, 'EXITED', 'ALL');

/*INSERT COMPANY-STATUS-DEFINITION
*/
INSERT INTO CompanyStatusDefinition(id, creationDate)
VALUES (48, '2023-09-25 07:51:19.0');
INSERT INTO CompanyStatusDefinition(id, creationDate)
VALUES (49, '2023-09-25 08:29:13.0');
INSERT INTO CompanyStatusDefinition(id, creationDate)
VALUES (50, '2023-09-25 08:31:21.0');

/*INSERT CompanyStatusDefinition_CompanyStatusConfig
*/
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (48, 189);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (48, 190);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (48, 191);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (48, 192);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (49, 193);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (49, 194);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (49, 195);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (49, 196);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (50, 197);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (50, 198);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (50, 199);
INSERT INTO CompanyStatusDefinition_CompanyStatusConfig(CompanyStatusDefinition_id, companyStatusConfigList_id)
VALUES (50, 200);

/*INSERT CompanyStatusConfig_Status
*/
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (190, 144);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (190, 145);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (190, 146);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (190, 147);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (191, 148);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (192, 149);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (194, 144);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (194, 145);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (194, 146);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (194, 147);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (195, 148);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (196, 149);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (199, 148);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (200, 149);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (198, 144);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (198, 145);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (198, 146);
INSERT INTO CompanyStatusConfig_Status(CONFIG_ID, STATUS_ID)
VALUES (198, 147);

/*INSERT TRANSITIONS
*/
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (365, '2023-09-25 07:48:52.0', 56);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (366, '2023-09-25 07:50:18.0', 57);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (367, '2023-09-25 07:50:48.0', 57);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (368, '2023-09-25 07:50:58.0', 58);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (369, '2023-09-25 07:51:19.0', 58);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (370, '2023-09-25 07:53:18.0', 58);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (371, '2023-09-25 07:53:32.0', 58);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (372, '2023-09-25 08:29:13.0', 59);
INSERT INTO TransitionSnapshot(id, creationDate, STATUS_GROUP_ID)
VALUES (373, '2023-09-25 08:31:21.0', 60);

/*INSERT TransitionItem
*/
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2418, NULL, 145, 144, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2419, NULL, 146, 145, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2420, NULL, 147, 146, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2421, NULL, 148, 147, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2422, NULL, 149, 148, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2423, NULL, 150, 147, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2424, NULL, 150, 146, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2425, NULL, 150, 145, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2426, NULL, 150, 144, 367, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2427, NULL, 145, 144, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2428, NULL, 146, 145, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2429, NULL, 147, 146, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2430, NULL, 148, 147, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2431, NULL, 149, 148, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2432, NULL, 150, 147, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2433, NULL, 150, 146, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2434, NULL, 150, 145, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2435, NULL, 150, 144, 368, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2436, NULL, 145, 144, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2437, NULL, 146, 145, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2438, NULL, 147, 146, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2439, NULL, 148, 147, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2440, NULL, 149, 148, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2441, NULL, 150, 147, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2442, NULL, 150, 146, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2443, NULL, 150, 145, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2444, NULL, 150, 144, 369, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2445, NULL, 145, 144, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2446, NULL, 146, 145, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2447, NULL, 147, 146, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2448, NULL, 148, 147, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2449, NULL, 149, 148, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2450, NULL, 150, 147, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2451, NULL, 150, 146, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2452, NULL, 150, 145, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2453, NULL, 150, 144, 370, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2454, NULL, 145, 144, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2455, NULL, 146, 145, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2456, NULL, 147, 146, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2457, NULL, 148, 147, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2458, NULL, 149, 148, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2459, NULL, 150, 147, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2460, NULL, 150, 146, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2461, NULL, 150, 145, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2462, NULL, 150, 144, 371, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2463, NULL, 145, 144, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2464, NULL, 146, 145, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2465, NULL, 147, 146, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2466, NULL, 148, 147, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2467, NULL, 149, 148, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2468, NULL, 150, 147, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2469, NULL, 150, 146, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2470, NULL, 150, 145, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2471, NULL, 150, 144, 372, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2472, NULL, 145, 144, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2473, NULL, 146, 145, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2474, NULL, 147, 146, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2475, NULL, 148, 147, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2476, NULL, 149, 148, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2477, NULL, 150, 147, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2478, NULL, 150, 146, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2479, NULL, 150, 145, 373, NULL);
INSERT INTO TransitionItem(id, CHECKLIST_INSTANCE_ID, DESTINATION_ID, SOURCE_ID, SNAPSHOT_ID,
                           processDefinition_id)
VALUES (2480, NULL, 150, 144, 373, NULL);


/*INSERT TEAM-DEFINITION, TeamGroup, TeamMember & TeamGroup_TeamMember
*/
INSERT INTO TeamDefinition(id, creationDate, relatedTo)
VALUES (35, '2023-09-25 07:53:18.0', 'WORKFLOW');
INSERT INTO TeamGroup(id, label, DEFINITION_ID)
VALUES (1, 'Deal Team', 35);
INSERT INTO TeamMember(id, label, `type`, boardMember, investmentTeamMember)
VALUES (1, 'Director', 'Simple', 0, 0);
INSERT INTO TeamGroup_TeamMember(TEAM_GROUP_ID, TEAM_MEMBER_ID)
VALUES (1, 1);

/*INSERT CUSTOM-WORKFLOW
*/
INSERT INTO CustomWorkflow(id, description, name)
VALUES (14, '', 'Test Workflow');

/*INSERT WorkflowDefinition
*/
INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
 CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (377, 'Test Workflow', 'CREATE_NEW_WORKFLOW', '2023-09-25 07:48:51.0', NULL, 14, 55,
        NULL, NULL, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (378, 'Test Workflow (1)', 'EDIT_STATUS', '2023-09-25 07:48:52.0', NULL, 14, 56, NULL,
        365, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (379, 'Test Workflow (2)', 'EDIT_STATUS', '2023-09-25 07:50:18.0', NULL, 14, 57, NULL,
        366, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (380, 'Test Workflow (3)', 'EDIT_TRANSITIONS', '2023-09-25 07:50:48.0', NULL, 14, 57,
        NULL, 367, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (381, 'Test Workflow (4)', 'EDIT_STATUS', '2023-09-25 07:50:58.0', 148, 14, 58, NULL,
        368, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (382, 'Test Workflow (5)', 'EDIT_COMPANY_STATUS', '2023-09-25 07:51:19.0', 148, 14, 58,
        NULL, 369, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (383, 'Test Workflow (6)', 'EDIT_TEAM_DEFINITION', '2023-09-25 07:53:18.0', 148, 14, 58,
        35, 370, NULL, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (384, 'Test Workflow (7)', 'EDIT_FOLLOW_ON', '2023-09-25 07:53:32.0', 148, 14, 58, 35,
        371, 14, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (385, 'Test Workflow (8)', 'EDIT_STATUS', '2023-09-25 08:29:13.0', 148, 14, 59, 35, 372,
        14, 0, true);

INSERT INTO WorkflowDefinition
(id, version, workflowModification, workflowModificationDate, COINV_FORK_STATUS_ID,
  CUSTOM_WORKFLOW_ID, STATUS_GROUP_ID, TEAM_DEFINITION_ID,
 TRANSITION_SNAPSHOT_ID, followOnCustomWorkflow_id, auditField, obsolete)
VALUES (386, 'Test Workflow (9)', 'EDIT_STATUS', '2023-09-25 08:31:21.0', 148, 14, 60, 35, 373,
        14, 0, true);


/*INSERT WORKFLOW-INSTANCE
*/
INSERT INTO WorkflowInstance(id, STATUS_ID)
VALUES (537, 144);

/*DEAL (MISSING COMPANY)
*/
# INSERT INTO Deal(DTYPE, id, asOfDate, confidential, creationDate, dropboxLink, eqFcy, eqLcy, icApproval, icApprovalDate, investmentType, postmoneyEval, premoneyEval, priceEarning, priceToBook, quasiEqFcy, quasiEqLcy, salaries, sales, sourceName, sourcingContext,
#                     company_id, currency_id, currentFollowOnDeal_id, firstInvestment_id, secondInvestment_id, operationType_id, quality_id, sourceType_id, team_id, parentDeal_id, coInvDescriptionApprovedTransaction, coInvEqFcy, coInvEqLcy, coInvIcApproval, coInvIcApprovalDate, coInvQuasiEqFcy, coInvQuasiEqLcy,
#                     disabled, subSTatus_id, comments, descriptionApprovedTransaction, loanAgr, reasonOfRejection, shareholdersAgr, soughtTransaction, useOfFunds, coInvestedFund_id, cashIn, cashInAmount, cashOut, cashOutAmount, identifiedRisk, investmentThesis, hotDeal_id, exitValoDate, investmentDate, spv_id, dealLead_id,
#                      dealOwner_id, exitTerm_id, screeningMemoLink, impactThesis, dynamicDealTeam_id, kpis, ticketSize, analyst_id, associate_id, source_id, transaction, investmentTypeEkuity_id, investmentTypeParam_id, investmentProfile, investmentRange_id, investmentOpportunityEquityValue, officersAndDirectorsInfo,
#                      held, ticketSizeLCY, singleCountryInvest, investmentTypeParameter_id, submittedForm_id, approved, allctCrit, customKeyFigures_id, customDealInfo_id, customValuationAtEntry_id, revenue, name, auditField, exchangeRate)
# VALUES ('Deal', 607, null, false, '2024-07-01 07:54:28', null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
#      7014, null, null, 1834, null, null, null, null, null, null, null, null, null, null, null, null, null, 0, null,
#       null, null, null, null, null, null, null, null, false, null, false, null, null, null, null, null, null, null, null, 1,
#        null, null, null, 1074, null, null, null, null, null, null, null, null, null, null, null, null, null,
#         null, null, 494, null, null, null, null, null, null, null, 'abc_ffffffffffffffff', false, null);


/*INSERT DYNAMIC-LIFE-CYCLE (MISSING DEAL)
*/
# INSERT INTO DynamicLifeCycle(id, DEAL_ID, WORKFLOW_DEFINITION_ID, WORKFLOW_INSTANCE_ID)
# VALUES (533, 607, 386, 537);

/*INSERT WorkflowDefinition_FollowOnApprovalStatus
*/
INSERT INTO WorkflowDefinition_FollowOnApprovalStatus(WORKFLOWDEFINITION_ID, STATUS_ID)
VALUES (384, 148);
INSERT INTO WorkflowDefinition_FollowOnApprovalStatus(WORKFLOWDEFINITION_ID, STATUS_ID)
VALUES (385, 148);
INSERT INTO WorkflowDefinition_FollowOnApprovalStatus(WORKFLOWDEFINITION_ID, STATUS_ID)
VALUES (386, 148);

/*INSERT WorkflowDefinition_FollowOnEnableStatus
*/
INSERT INTO WorkflowDefinition_FollowOnEnableStatus(WORKFLOWDEFINITION_ID, STATUS_ID)
VALUES (384, 148);
INSERT INTO WorkflowDefinition_FollowOnEnableStatus(WORKFLOWDEFINITION_ID, STATUS_ID)
VALUES (385, 148);

/*INSERT WorkflowDefinition_Cashflow_Status
*/
INSERT INTO WorkflowDefinition_Cashflow_Status(WORKFLOWDEF_ID, STATUS_ID)
VALUES (381, 148);
INSERT INTO WorkflowDefinition_Cashflow_Status(WORKFLOWDEF_ID, STATUS_ID)
VALUES (382, 148);
INSERT INTO WorkflowDefinition_Cashflow_Status(WORKFLOWDEF_ID, STATUS_ID)
VALUES (383, 148);
INSERT INTO WorkflowDefinition_Cashflow_Status(WORKFLOWDEF_ID, STATUS_ID)
VALUES (384, 148);
INSERT INTO WorkflowDefinition_Cashflow_Status(WORKFLOWDEF_ID, STATUS_ID)
VALUES (386, 148);
