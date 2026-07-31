import { Address, AfricinvestEntity, ContactInfo } from 'models-lib';

export class Contact {
  firstName: string;
  lastName: string;
  jobTitle: string;
  mails?: string[];
  emails?: ContactInfo[] = [];
  mainMail: string;
  employedBy: any;
  category: string;
  infos: ContactInfo[] = [];
  addresses: Address[];
  contactOwner: AfricinvestEntity[] = [];

  constructor() {}
}
