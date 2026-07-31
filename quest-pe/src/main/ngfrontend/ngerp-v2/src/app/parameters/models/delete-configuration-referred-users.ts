import { UserManagement } from 'models-lib';

export class DeleteConfigurationReferredUsers {
  id: number;
  deletionReferredUsers: UserManagement[];
  topManagementUsers: UserManagement[];
  primaryAssessmentUsers: UserManagement[];
  relatedEntityType: string;
  deleteValidationRequired: boolean;
  accessRightReferredUsers: UserManagement[];
  accessRightValidationRequired: boolean;
  includeSuperAdminForDeleteValidation: boolean;
  includeSuperAdminForRbacValidation: boolean;
  taskOpportunityValidationRequired: boolean;
  constructor() {
    this.deletionReferredUsers = [];
    this.topManagementUsers = [];
    this.primaryAssessmentUsers = [];
    this.accessRightReferredUsers = [];
  }
}
