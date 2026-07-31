import { Document } from '../documents/document';

export class AIUser {
  backOffice: boolean;
  email: string;
  firstName: string;
  id: number;
  lastName: string;
  login: string;
  image: Document;
  extraDetails:any
  constructor() {}
}
