import { AfricinvestEntity } from 'models-lib';

export class OldContact {
  id: number;
  firstName: string;
  lastName: string;
  type: string;
  employedBy: AfricinvestEntity;
  employeeName: string = '';
  jobTitle: string;
  mainMail: string;
  mainPhone: string;
  address: string;
  strategy: any;
  identicalContactId: number;
  sameMailTest: boolean;

  constructor() {
    this.employedBy = new AfricinvestEntity();
  }
}
