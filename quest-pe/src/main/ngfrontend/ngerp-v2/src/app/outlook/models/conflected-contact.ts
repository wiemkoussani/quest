import { AfricinvestEntity } from 'models-lib';

export class ConflectedContact {
  id: number;
  firstName: string;
  lastName: string;
  type: string;
  employee: AfricinvestEntity;
  employeeName: string = '';
  jobTitle: string;
  email: string;
  phone: string;
  address: string;
  strategy: any;
  identicalContactId: number;
  sameMailTest: boolean;
  selectedFirstName: string;
  constructor() {
    this.employee = new AfricinvestEntity();
  }
}
