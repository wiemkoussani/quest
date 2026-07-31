import { UserManagement, Document } from 'models-lib';
import { FollowUp } from 'src/app/follow-up/models/follow-up';
import { DynamicConfiguration } from 'src/app/role-access-management/models/dynamic-configuration';
import { FundDocumentAccessConfig } from 'src/app/role-access-management/models/fundDocumentAccessConfig';

export class ManualTask {
  id: number;
  subject: string;
  description: string;
  assignees: UserManagement[];
  documents: Document[];
  deadlineDate: Date;
  createdBy: any;
  status: string;
  creationDate: Date;
  date: Date;
  relatedAccessRightConfiguration: DynamicConfiguration;
  currentAccessRightConfiguration: DynamicConfiguration;
  fundDocumentAccessConfigDto: FundDocumentAccessConfig;
  followUp: FollowUp;

  constructor() {
    this.assignees = [];
    this.documents = [];
  }
}
