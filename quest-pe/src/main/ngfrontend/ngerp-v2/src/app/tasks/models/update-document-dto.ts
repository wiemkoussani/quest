import { UserManagement } from 'models-lib';
export class UpdateDocumentDto {
  id: number;
  creationDate: Date;
  concernedUser: UserManagement;
  document: Document;
}
