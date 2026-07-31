import { Role } from 'models-lib';

export class FundDocumentAccessConfig {
  id: number;
  categories: any[];
  relatedRoles: Role[] = [];
  whiteList: any[];
  blackList: any[];
  authRoles: Role[] = [];
  constructor() {
    this.categories = [];
  }
}
