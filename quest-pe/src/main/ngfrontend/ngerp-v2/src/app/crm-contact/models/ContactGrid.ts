import { AfricinvestEntity, Document } from 'models-lib';

export class ContactGrid {
  address: string;
  contactOwner: AfricinvestEntity;
  email: string;
  employee: AfricinvestEntity;
  firstName: string;
  id: number;
  jobTitle: any;
  jobTitleName: string;
  lastName: string;
  phone: string;
  type: string;
  identicalContactId: number;
  sameMailTest: boolean;
  followed: boolean;
  businessCard: Document;
  profilePicture: any;
  card: string | ArrayBuffer;
  permissionLevel: number;
  constructor() {
    this.contactOwner = new AfricinvestEntity();
    this.employee = new AfricinvestEntity();
    this.card = null;
  }
}
