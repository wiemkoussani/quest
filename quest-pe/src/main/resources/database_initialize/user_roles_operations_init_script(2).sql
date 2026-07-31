/*INSERT ROLES
*/
INSERT INTO `roles`
VALUES (1, '2023-02-07 08:59:05', _binary '\0', 'Role Administrateur', 'STATIC'),
       (2, '2022-05-10 09:44:04', _binary '\0', 'Simple User', 'STATIC');

/*INSERT OPERATIONS
*/
INSERT INTO `operations` (`id`, `operation`)
VALUES (1, 'addContact');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('2', 'showContactModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('3', 'showPipelineModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('4', 'addDeal');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('5', 'showPortfolioModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('6', 'addActionPlan');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('7', 'addAlert');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('8', 'addReceivable');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('9', 'showFundModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('10', 'addFund');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('11', 'showFundRaisingModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('12', 'addActivity');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('13', 'addEvent');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('14', 'addFundRaising');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('15', 'showInvestorModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('16', 'addInvestor');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('17', 'showUserManagementModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('18', 'addUser');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('19', 'addRole');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('20', 'showParametersModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('21', 'editParameters');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('22', 'removeContact');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('23', 'importContactsFromExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('24', 'exportContactsToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('25', 'addCompany');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('26', 'exportDealsToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('27', 'removeDeal');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('28', 'importPortfolioCompaniesFromExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('29', 'exportActionPlansToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('30', 'removeEvent');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('31', 'addFundCashflow');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('32', 'exportFundPortfolioToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('33', 'removeFund');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('34', 'exportFundCashflowToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('35', 'removeFundRaising');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('36', 'exportFundRaisingToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('37', 'exportInvestorsToExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('38', 'importInvestorsFromExcel');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('39', 'removeInvestor');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('40', 'updateProfile');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('41', 'editRole');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('42', 'removeRole');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('43', 'removeUser');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('44', 'addPortalInvestor');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('45', 'addPortalCompany');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('46', 'removeParameters');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('47', 'addParameters');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('48', 'removeActivity');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('49', 'editPortfolioCompanies');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('50', 'removeFundCashflow');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('51', 'showOutlookModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('52', 'showCalendarModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('53', 'showAdministrationModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('54', 'showPrivateEmail');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('55', 'showPrivatePhone');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('56', 'showPrivateDocument');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('57', 'showCommitteeModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('58', 'addCommittee');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('59', 'showCommitteeModule');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('60', 'addCommittee');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('61', 'viewOverview');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('62', 'viewAllDetails');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('63', 'viewOverview');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('64', 'viewAllDetails');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('65', 'showCommitteeFollowUpTopic');
INSERT INTO `operations` (`id`, `operation`)
VALUES ('66', 'showCommitteeFollowUpTopic');

/*INSERT ROLES_OPERATIONS
*/
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '1');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '2');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '2');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '3');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '3');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '4');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '4');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '5');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '5');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '6');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '6');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '7');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '7');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '8');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '8');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '9');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '9');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '10');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '10');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '11');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '11');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '12');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '12');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '13');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '13');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '14');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '14');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '15');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '15');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '16');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '16');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '17');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '17');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '18');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '19');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '21');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '22');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '23');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '23');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '24');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '24');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '25');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '25');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '26');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '26');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '27');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '28');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '28');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '29');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '29');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '30');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '31');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '31');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '32');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '32');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '33');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '34');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '34');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '35');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '36');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '36');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '37');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '37');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '38');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '38');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '39');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '40');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '40');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '41');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '42');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '43');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '44');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '45');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '46');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '47');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '48');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '49');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '49');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '50');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '51');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '51');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '52');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '52');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '53');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '54');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '55');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '56');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '59');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '59');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '60');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '60');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '61');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '62');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '63');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '63');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('1', '64');
INSERT INTO `roles_operations` (`roles_id`, `operations_id`)
VALUES ('2', '64');

/*INSERT USER AND ASSIGN SUPER-ADMIN ROLE
*/
INSERT INTO `ai_users` (`id`, `entitySubType`, `entityType`, `TemporaryAccess`, `backOffice`,
                        `disabled`, `email`, `enabled`, `firstName`, `language`, `lastName`,
                        `locked`, `login`, `mustChangedPassword`, `nbFailed`, `password`,
                        `superAdmin`, `type`)
VALUES (1, NULL, NULL, 0, 0, 0, 'leonore_email@yopmail.com', 1, 'Leonore', 'English',
        'devilleneuve', 0, 'demo_pe', 0, 0,
        '$2a$10$77H8Ju9mIBDegwnjZ0jNa.byTa3olg9m/d0Q4QTF2GAZTwps2bOCS', 1, 0);
INSERT INTO `ai_users_roles` (`ai_users_id`, `roles_id`)
VALUES ('1', '1');

INSERT INTO AfricinvestEntitySummary
(id, name, subType, `type`, africinvestEntity_id, active, category)
VALUES (1, 'Leonore devilleneuve', 'USER', 'USER', 1, 1, NULL);


