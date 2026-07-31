#INSERT CUSTOM-FORMS
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (1, '2022-11-29 16:15:29.0', 'CONTACT_PROFILE', '2023-09-25 07:26:23.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (2, '2022-11-29 16:15:29.0', 'CONTACT_KYC', '2023-09-25 07:33:49.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (3, '2022-11-29 16:15:29.0', 'FUND_PROFILE', '2022-11-29 16:15:29.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (4, '2022-11-29 16:15:30.0', 'COMPANY_PROFILE', '2022-11-29 16:15:30.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (5, '2022-11-29 16:15:30.0', 'INVESTOR_PROFILE', '2023-09-25 07:34:20.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (6, '2022-11-29 16:15:30.0', 'INVESTOR_KYC', '2023-02-24 09:40:58.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (7, '2022-12-06 16:38:56.0', 'KEY_FIGURES', '2023-05-16 09:25:13.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (8, '2022-12-07 14:15:49.0', 'VALUATION_AT_ENTRY', '2022-12-27 14:42:34.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (9, '2022-12-07 14:15:49.0', 'OTHER_DEAL_INFO', '2023-02-28 10:08:36.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (10, '2022-12-08 15:52:02.0', 'DEAL_OVERVIEW', '2023-09-25 07:34:09.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (12, '2023-01-04 18:23:15.0', 'EXIT_OUTLOOK', '2023-01-04 18:23:15.0');
INSERT INTO CustomForm (id, created_at, entityScope, updated_at)
VALUES (13, '2023-02-14 11:27:08.0', 'ESG_SNAPSHOT', '2023-02-14 11:27:08.0');

#INSERT CUSTOM-FIELD-SETS
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (1, 'Contact information', 0, 'Contact: Information', 1, 1, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (2, 'Affiliation', 1, 'Contact: Affiliation', 1, 1, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (3, 'Region', 2, 'Contact: Region', 1, 1, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (4, 'KYC', 0, 'Contact KYC', 1, 2, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (5, 'Profile', 0, 'Fund: Profile', 1, 3, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (6, 'Main Terms', 1, 'Fund: Main Terms', 1, 3, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (7, 'Fees', 2, 'Fund: Fees', 1, 3, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (8, 'Dates', 3, 'Fund: Dates', 1, 3, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (9, 'Main Information', 0, 'Company: main form', 1, 4, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (10, 'Region', 1, 'Company: region form', 1, 4, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (11, 'Activity', 2, 'Company: activity form', 1, 4, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (12, 'Main terms', 3, 'Company: mainterms form', 1, 4, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (13, 'Profile', 0, 'Investor: main profile', 1, 5, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (14, 'Profile', 0, 'Investor: KYC profile', 1, 6, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (16, 'Key figures', 0, 'Deal: keyFigures', 1, 7, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (17, 'Valuation at Entry', 0, 'Deal: valuationAtEntry', 1, 8, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (21, 'Email', 3, 'Contact: Email', 1, 1, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (22, 'Phone', 4, 'Contact: Phone', 1, 1, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (29, 'ESG Snapshot', 0, 'ESG: ESGSnapshot', 1, 13, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (30, 'Development Impact', 1, 'ESG: devImpactFieldset', 1, 13, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (31, 'ESG Snapshot', 0, 'ESG: ESGSnapshot', 1, 13, NULL);
INSERT INTO custom_field_set
(id, fieldsetName, fieldsetOrder, htmlId, staticFieldset, customForm_id, visibilityConfiguration_id)
VALUES (32, 'Development Impact', 1, 'ESG: devImpactFieldset', 1, 13, NULL);


